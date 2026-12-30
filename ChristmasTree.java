public class ChristmasTree {
    static final String RESET = "\u001B[0m";
    static final String GREEN = "\u001B[32m";
    static final String DARK_GREEN = "\u001B[92m";
    static final String RED = "\u001B[91m";
    static final String YELLOW = "\u001B[93m";
    static final String BLUE = "\u001B[94m";
    static final String BROWN = "\u001B[33m";
    static final String WHITE = "\u001B[97m";
    static final String CYAN = "\u001B[96m";
    static final String MAGENTA = "\u001B[95m";

    public static void main(String[] args) throws InterruptedException {
        int height = 35; // VERY BIG

        while (true) {
            System.out.print("\u001B[H\u001B[2J");
            System.out.flush();

            // Snow top
            System.out.println(WHITE + "  *  .   *    .  *     .   *   .    *    .   *   .  *     .    *  .   *    .   *   . " + RESET);

            // Big Star
            printCenter(height, YELLOW + "      ★      " + RESET);
            printCenter(height, YELLOW + "   \\  |  /   " + RESET);
            printCenter(height, YELLOW + "  --  ★  --  " + RESET);
            printCenter(height, YELLOW + "   /  |  \\   " + RESET);

            // Tree - layered for beauty
            for (int i = 1; i <= height; i++) {
                // Left snow
                if (i % 4 == 0) System.out.print(WHITE + " * " + RESET);
                else System.out.print("   ");

                for (int j = 1; j <= height - i; j++) {
                    System.out.print(" ");
                }
                for (int k = 1; k <= (2 * i - 1); k++) {
                    int rand = (int) (Math.random() * 15);
                    
                    // Garland line every 5 rows
                    if (i % 5 == 0 && k % 3 == 0) {
                        System.out.print(YELLOW + "~" + RESET);
                    }
                    else if (rand == 0) System.out.print(RED + "●" + RESET);
                    else if (rand == 1) System.out.print(YELLOW + "●" + RESET);
                    else if (rand == 2) System.out.print(BLUE + "●" + RESET);
                    else if (rand == 3) System.out.print(MAGENTA + "●" + RESET);
                    else if (rand == 4) System.out.print(CYAN + "●" + RESET);
                    else if (rand == 5) System.out.print(WHITE + "✦" + RESET);
                    else System.out.print((k % 2 == 0 ? GREEN : DARK_GREEN) + "*" + RESET);
                }

                // Right snow
                if (i % 3 == 0) System.out.print(WHITE + "  * " + RESET);
                System.out.println();
            }

            // Trunk
            for (int i = 0; i < 5; i++) {
                printCenter(height, BROWN + "|||||||||" + RESET);
            }

            // Presents under tree
            printCenter(height, RED + "[🎁] " + RESET + GREEN + "[🎁] " + RESET + BLUE + "[🎁] " + RESET + MAGENTA + "[🎁]" + RESET);
            printCenter(height, WHITE + "=================================================" + RESET);
            System.out.println();

            // BIG TEXT
            printCenter(height, RED + "╔═══════════════════════════════════════╗" + RESET);
            printCenter(height, RED + "║" + RESET + YELLOW + "    Merry Christmas from Brian     " + RESET + RED + "║" + RESET);
            printCenter(height, RED + "╚═══════════════════════════════════════╝" + RESET);
            System.out.println();
            printCenter(height, CYAN + "★ Wishing You Joy, Peace & Blessings ★" + RESET);
            System.out.println(WHITE + "  .   *    .  *     .   *   .    *    .   *   .  *     .    *  .   *    .   *   .  * " + RESET);

            Thread.sleep(450);
        }
    }

    static void printCenter(int height, String text) {
        int visibleLength = text.replaceAll("\u001B\\[[;\\d]*m", "").length();
        int spaces = height - (visibleLength / 2);
        for (int i = 0; i < spaces; i++) System.out.print(" ");
        System.out.println(text);
    }
}
