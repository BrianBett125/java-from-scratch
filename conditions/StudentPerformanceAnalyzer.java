import java.util.Scanner;

public class StudentPerformanceAnalyzer {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        System.out.println("======================================");
        System.out.println("     STUDENT PERFORMANCE ANALYZER");
        System.out.println("======================================");

        System.out.print("Enter student name: ");
        String name = scanner.nextLine();

        System.out.print("Enter age: ");
        int age = scanner.nextInt();

        System.out.print("Enter Mathematics marks: ");
        double mathematics = scanner.nextDouble();

        System.out.print("Enter English marks: ");
        double english = scanner.nextDouble();

        System.out.print("Enter Computer Science marks: ");
        double computerScience = scanner.nextDouble();

        System.out.print("Enter attendance percentage: ");
        double attendance = scanner.nextDouble();

        // Calculate average
        double total = mathematics + english + computerScience;
        double average = total / 3;

        System.out.println("\n======================================");
        System.out.println("         PERFORMANCE REPORT");
        System.out.println("======================================");

        System.out.println("Student: " + name);
        System.out.println("Age: " + age);
        System.out.println("Average: " + average + "%");
        System.out.println("Attendance: " + attendance + "%");

        /*
         * ==========================================
         * AGE VALIDATION
         * ==========================================
         */

        if (age < 13) {
            System.out.println("Status: Too young for this program.");
        } else if (age >= 13 && age <= 17) {
            System.out.println("Category: Teen student.");
        } else if (age >= 18 && age <= 25) {
            System.out.println("Category: Young adult student.");
        } else {
            System.out.println("Category: Adult student.");
        }

        /*
         * ==========================================
         * INDIVIDUAL SUBJECT CONDITIONS
         * ==========================================
         */

        System.out.println("\n--- Subject Grades ---");

        // Mathematics
        if (mathematics >= 80) {
            System.out.println("Mathematics: A");
        } else if (mathematics >= 70) {
            System.out.println("Mathematics: B");
        } else if (mathematics >= 60) {
            System.out.println("Mathematics: C");
        } else if (mathematics >= 50) {
            System.out.println("Mathematics: D");
        } else {
            System.out.println("Mathematics: F");
        }

        // English
        if (english >= 80) {
            System.out.println("English: A");
        } else if (english >= 70) {
            System.out.println("English: B");
        } else if (english >= 60) {
            System.out.println("English: C");
        } else if (english >= 50) {
            System.out.println("English: D");
        } else {
            System.out.println("English: F");
        }

        // Computer Science
        if (computerScience >= 80) {
            System.out.println("Computer Science: A");
        } else if (computerScience >= 70) {
            System.out.println("Computer Science: B");
        } else if (computerScience >= 60) {
            System.out.println("Computer Science: C");
        } else if (computerScience >= 50) {
            System.out.println("Computer Science: D");
        } else {
            System.out.println("Computer Science: F");
        }

        /*
         * ==========================================
         * OVERALL PERFORMANCE
         * ==========================================
         */

        System.out.println("\n--- Overall Result ---");

        if (average >= 80 && attendance >= 75) {

            System.out.println("Grade: A");
            System.out.println("Performance: Excellent");

            // Nested condition
            if (mathematics >= 90 && computerScience >= 90) {
                System.out.println("Special Recognition: STEM Excellence Award");
            }

        } else if (average >= 70 && attendance >= 70) {

            System.out.println("Grade: B");
            System.out.println("Performance: Very Good");

        } else if (average >= 60 && attendance >= 65) {

            System.out.println("Grade: C");
            System.out.println("Performance: Good");

        } else if (average >= 50 && attendance >= 60) {

            System.out.println("Grade: D");
            System.out.println("Performance: Satisfactory");

        } else {

            System.out.println("Grade: F");
            System.out.println("Performance: Poor");
        }

        /*
         * ==========================================
         * ATTENDANCE CONDITIONS
         * ==========================================
         */

        System.out.println("\n--- Attendance Status ---");

        if (attendance >= 90) {
            System.out.println("Attendance: Outstanding");
        } else if (attendance >= 75) {
            System.out.println("Attendance: Good");
        } else if (attendance >= 60) {
            System.out.println("Attendance: Warning");
        } else {
            System.out.println("Attendance: Critical");
        }

        /*
         * ==========================================
         * SCHOLARSHIP ELIGIBILITY
         * ==========================================
         */

        System.out.println("\n--- Scholarship Evaluation ---");

        if (average >= 85 && attendance >= 90) {

            System.out.println("Scholarship: FULL SCHOLARSHIP");

        } else if (average >= 75 && attendance >= 80) {

            System.out.println("Scholarship: PARTIAL SCHOLARSHIP");

        } else if (average >= 65 && attendance >= 75) {

            System.out.println("Scholarship: NOT ELIGIBLE YET");

        } else {

            System.out.println("Scholarship: NOT ELIGIBLE");
        }

        /*
         * ==========================================
         * SUBJECT FAILURE CHECK
         * ==========================================
         */

        System.out.println("\n--- Subject Risk Analysis ---");

        if (mathematics < 50 || english < 50 || computerScience < 50) {

            System.out.println("Warning: Student has failed at least one subject.");

            if (mathematics < 50) {
                System.out.println("Action Required: Improve Mathematics.");
            }

            if (english < 50) {
                System.out.println("Action Required: Improve English.");
            }

            if (computerScience < 50) {
                System.out.println("Action Required: Improve Computer Science.");
            }

        } else {

            System.out.println("All subjects passed.");
        }

        /*
         * ==========================================
         * STUDENT STATUS
         * ==========================================
         */

        System.out.println("\n--- Final Student Status ---");

        if (average >= 70 && attendance >= 75
                && mathematics >= 50
                && english >= 50
                && computerScience >= 50) {

            System.out.println("Status: PROMOTED");

        } else if (average >= 50
                && attendance >= 60
                && mathematics >= 40
                && english >= 40
                && computerScience >= 40) {

            System.out.println("Status: PROMOTED WITH CONDITIONS");

        } else {

            System.out.println("Status: NOT PROMOTED");
        }

        /*
         * ==========================================
         * PERFORMANCE LEVEL USING SWITCH
         * ==========================================
         */

        int performanceLevel;

        if (average >= 80) {
            performanceLevel = 1;
        } else if (average >= 70) {
            performanceLevel = 2;
        } else if (average >= 60) {
            performanceLevel = 3;
        } else if (average >= 50) {
            performanceLevel = 4;
        } else {
            performanceLevel = 5;
        }

        System.out.println("\n--- Performance Level ---");

        switch (performanceLevel) {

            case 1:
                System.out.println("Level 1: Exceptional student.");
                break;

            case 2:
                System.out.println("Level 2: High-performing student.");
                break;

            case 3:
                System.out.println("Level 3: Average-performing student.");
                break;

            case 4:
                System.out.println("Level 4: Student needs improvement.");
                break;

            case 5:
                System.out.println("Level 5: Student requires academic intervention.");
                break;

            default:
                System.out.println("Unknown performance level.");
        }

        /*
         * ==========================================
         * FINAL DECISION
         * ==========================================
         */

        System.out.println("\n======================================");
        System.out.println("             FINAL DECISION");
        System.out.println("======================================");

        if (average >= 80 && attendance >= 85) {

            System.out.println(name + " is an outstanding student.");

        } else if (average >= 70 && attendance >= 75) {

            System.out.println(name + " is performing very well.");

        } else if (average >= 60 && attendance >= 65) {

            System.out.println(name + " has satisfactory performance.");

        } else if (average >= 50 && attendance >= 60) {

            System.out.println(name + " needs to improve academic performance.");

        } else {

            System.out.println(name + " requires immediate academic intervention.");
        }

        scanner.close();
    }
}
