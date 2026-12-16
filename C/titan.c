
#define _POSIX_C_SOURCE 200809L

#include <stdio.h>
#include <stdlib.h>
#include <stdint.h>
#include <stdbool.h>
#include <stddef.h>
#include <string.h>
#include <stdatomic.h>
#include <pthread.h>
#include <unistd.h>
#include <errno.h>
#include <time.h>
#include <inttypes.h>

#define TITAN_VERSION "1.0.0"
#define MAX_WORKERS 8
#define ARENA_SIZE (1024 * 1024)
#define CACHE_LINE 64

typedef struct {
    atomic_uint_fast64_t allocated;
    atomic_uint_fast64_t freed;
    atomic_uint_fast64_t tasks_completed;
    atomic_uint_fast64_t tasks_failed;
    atomic_bool running;
} TitanMetrics;

typedef struct {
    void *memory;
    size_t capacity;
    size_t offset;
    pthread_mutex_t lock;
} MemoryArena;

typedef enum {
    TASK_PENDING,
    TASK_RUNNING,
    TASK_COMPLETED,
    TASK_FAILED
} TaskState;

typedef struct TitanTask {
    uint64_t id;
    void *(*execute)(void *);
    void *argument;
    void *result;
    atomic_int state;
    struct TitanTask *next;
} TitanTask;

typedef struct {
    TitanTask *head;
    TitanTask *tail;
    size_t size;
    pthread_mutex_t mutex;
    pthread_cond_t condition;
} TaskQueue;

typedef struct {
    unsigned int worker_id;
    TaskQueue *queue;
    TitanMetrics *metrics;
} WorkerContext;

typedef struct {
    MemoryArena arena;
    TaskQueue queue;
    TitanMetrics metrics;
    pthread_t workers[MAX_WORKERS];
    WorkerContext contexts[MAX_WORKERS];
    unsigned int worker_count;
    atomic_uint_fast64_t next_task_id;
} TitanRuntime;

/* ---------- MEMORY MANAGEMENT ---------- */

static bool arena_init(MemoryArena *arena, size_t capacity) {
    arena->memory = malloc(capacity);

    if (!arena->memory)
        return false;

    arena->capacity = capacity;
    arena->offset = 0;

    return pthread_mutex_init(&arena->lock, NULL) == 0;
}

static void *arena_alloc(MemoryArena *arena, size_t size) {
    pthread_mutex_lock(&arena->lock);

    const size_t alignment = alignof(max_align_t);
    size_t padding = (alignment -
        (arena->offset % alignment)) % alignment;

    if (size > arena->capacity ||
        padding > arena->capacity - arena->offset ||
        size > arena->capacity - arena->offset - padding) {
        pthread_mutex_unlock(&arena->lock);
        return NULL;
    }

    arena->offset += padding;

    void *ptr = (char *)arena->memory + arena->offset;
    arena->offset += size;

    pthread_mutex_unlock(&arena->lock);

    return ptr;
}

static void arena_destroy(MemoryArena *arena) {
    free(arena->memory);
    pthread_mutex_destroy(&arena->lock);
}

/* ---------- TASK QUEUE ---------- */

static bool queue_init(TaskQueue *queue) {
    queue->head = NULL;
    queue->tail = NULL;
    queue->size = 0;

    if (pthread_mutex_init(&queue->mutex, NULL) != 0)
        return false;

    if (pthread_cond_init(&queue->condition, NULL) != 0) {
        pthread_mutex_destroy(&queue->mutex);
        return false;
    }

    return true;
}

static void queue_push(TaskQueue *queue, TitanTask *task) {
    task->next = NULL;

    pthread_mutex_lock(&queue->mutex);

    if (queue->tail)
        queue->tail->next = task;
    else
        queue->head = task;

    queue->tail = task;
    queue->size++;

    pthread_cond_signal(&queue->condition);

    pthread_mutex_unlock(&queue->mutex);
}

static TitanTask *queue_pop(TaskQueue *queue,
                            const atomic_bool *running) {
    pthread_mutex_lock(&queue->mutex);

    while (!queue->head &&
           atomic_load(running)) {
        pthread_cond_wait(&queue->condition,
                          &queue->mutex);
    }

    TitanTask *task = queue->head;

    if (task) {
        queue->head = task->next;

        if (!queue->head)
            queue->tail = NULL;

        queue->size--;
    }

    pthread_mutex_unlock(&queue->mutex);

    return task;
}

/* ---------- TASK EXECUTION ---------- */

static void *worker_main(void *argument) {
    WorkerContext *context = argument;

    printf("[WORKER %u] Online\n",
           context->worker_id);

    while (true) {
        TitanTask *task = queue_pop(
            context->queue,
            &context->metrics->running
        );

        if (!task) {
            if (!atomic_load(
                    &context->metrics->running))
                break;

            continue;
        }

        atomic_store(&task->state, TASK_RUNNING);

        printf("[WORKER %u] Executing task %" PRIu64 "\n",
               context->worker_id,
               task->id);

        task->result = task->execute(task->argument);

        if (task->result) {
            atomic_store(&task->state, TASK_COMPLETED);

            atomic_fetch_add(
                &context->metrics->tasks_completed, 1
            );
        } else {
            atomic_store(&task->state, TASK_FAILED);

            atomic_fetch_add(
                &context->metrics->tasks_failed, 1
            );
        }
    }

    printf("[WORKER %u] Offline\n",
           context->worker_id);

    return NULL;
}

/* ---------- RUNTIME INITIALIZATION ---------- */

static bool titan_init(TitanRuntime *runtime,
                       unsigned int workers) {
    if (workers == 0 || workers > MAX_WORKERS)
        return false;

    memset(runtime, 0, sizeof(*runtime));

    if (!arena_init(&runtime->arena, ARENA_SIZE))
        return false;

    if (!queue_init(&runtime->queue)) {
        arena_destroy(&runtime->arena);
        return false;
    }

    atomic_init(&runtime->metrics.allocated, 0);
    atomic_init(&runtime->metrics.freed, 0);
    atomic_init(&runtime->metrics.tasks_completed, 0);
    atomic_init(&runtime->metrics.tasks_failed, 0);
    atomic_init(&runtime->metrics.running, true);

    atomic_init(&runtime->next_task_id, 1);

    runtime->worker_count = workers;

    for (unsigned int i = 0; i < workers; i++) {
        runtime->contexts[i] = (WorkerContext) {
            .worker_id = i,
            .queue = &runtime->queue,
            .metrics = &runtime->metrics
        };

        if (pthread_create(
                &runtime->workers[i],
                NULL,
                worker_main,
                &runtime->contexts[i]) != 0) {

            atomic_store(&runtime->metrics.running, false);

            pthread_mutex_lock(&runtime->queue.mutex);
            pthread_cond_broadcast(&runtime->queue.condition);
            pthread_mutex_unlock(&runtime->queue.mutex);

            for (unsigned int j = 0; j < i; j++)
                pthread_join(runtime->workers[j], NULL);

            return false;
        }
    }

    return true;
}

/* ---------- TASK SUBMISSION ---------- */

static bool titan_submit(TitanRuntime *runtime,
                         void *(*function)(void *),
                         void *argument) {
    if (!atomic_load(&runtime->metrics.running) ||
        !function)
        return false;

    TitanTask *task = arena_alloc(
        &runtime->arena,
        sizeof(TitanTask)
    );

    if (!task)
        return false;

    task->id = atomic_fetch_add(
        &runtime->next_task_id, 1
    );

    task->execute = function;
    task->argument = argument;
    task->result = NULL;

    atomic_init(&task->state, TASK_PENDING);

    atomic_fetch_add(&runtime->metrics.allocated, 1);

    queue_push(&runtime->queue, task);

    return true;
}

/* ---------- SHUTDOWN ---------- */

static void titan_shutdown(TitanRuntime *runtime) {
    atomic_store(&runtime->metrics.running, false);

    pthread_mutex_lock(&runtime->queue.mutex);
    pthread_cond_broadcast(&runtime->queue.condition);
    pthread_mutex_unlock(&runtime->queue.mutex);

    for (unsigned int i = 0;
         i < runtime->worker_count;
         i++) {
        pthread_join(runtime->workers[i], NULL);
    }

    printf("\n========== TITAN METRICS ==========\n");

    printf("Completed: %" PRIuFAST64 "\n",
        atomic_load(&runtime->metrics.tasks_completed));

    printf("Failed: %" PRIuFAST64 "\n",
        atomic_load(&runtime->metrics.tasks_failed));

    printf("Submitted: %" PRIuFAST64 "\n",
        atomic_load(&runtime->metrics.allocated));

    printf("===================================\n");

    pthread_cond_destroy(&runtime->queue.condition);
    pthread_mutex_destroy(&runtime->queue.mutex);

    arena_destroy(&runtime->arena);
}

/* ---------- DEMONSTRATION ---------- */

static void *compute_task(void *argument) {
    int value = *(int *)argument;

    uint64_t *result = malloc(sizeof(*result));

    if (!result)
        return NULL;

    *result = 1;

    for (int i = 1; i <= value; i++) {
        if (*result > UINT64_MAX / (uint64_t)i) {
            free(result);
            return NULL;
        }

        *result *= (uint64_t)i;
    }

    printf("Factorial(%d) = %" PRIu64 "\n",
           value, *result);

    return result;
}

int main(void) {
    TitanRuntime runtime;

    printf("TITAN Runtime v%s\n", TITAN_VERSION);

    if (!titan_init(&runtime, 4)) {
        fprintf(stderr, "Runtime initialization failed\n");
        return EXIT_FAILURE;
    }

    int inputs[] = {5, 8, 10, 12, 15, 18, 20, 21};

    for (size_t i = 0;
         i < sizeof(inputs) / sizeof(inputs[0]);
         i++) {
        if (!titan_submit(
                &runtime,
                compute_task,
                &inputs[i])) {
            fprintf(stderr, "Task submission failed\n");
        }
    }

    sleep(2);

    titan_shutdown(&runtime);

    return EXIT_SUCCESS;
}

