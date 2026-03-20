public class Printer {

    private static final String RESET  = "\u001B[0m";
    private static final String BOLD   = "\u001B[1m";
    private static final String PURPLE = "\u001B[35m";
    private static final String GREEN  = "\u001B[32m";
    private static final String RED    = "\u001B[31m";
    private static final String CYAN   = "\u001B[36m";
    private static final String GRAY   = "\u001B[90m";
    private static final String YELLOW = "\u001B[33m";

    public static void header(String title) {
        String line = "=".repeat(title.length() + 4);
        System.out.println();
        System.out.println(PURPLE + BOLD + "+" + line + "+" + RESET);
        System.out.println(PURPLE + BOLD + "|  " + title + "  |" + RESET);
        System.out.println(PURPLE + BOLD + "+" + line + "+" + RESET);
        System.out.println();
    }

    public static void section(String title) {
        System.out.println(CYAN + BOLD + ">> " + title + RESET);
        System.out.println(GRAY + "-".repeat(40) + RESET);
    }

    public static void success(String message) {
        System.out.println(GREEN + "  [OK] " + RESET + message);
    }

    public static void error(String message) {
        System.out.println(RED + "  [ERROR] " + RESET + message);
    }

    public static void info(String label, String value) {
        System.out.println(GRAY + "  " + label + ": " + RESET + value);
    }

    public static void row(int index, String value) {
        System.out.println(CYAN + "  [" + index + "] " + RESET + value);
    }

    public static void warning(String message) {
        System.out.println(YELLOW + "  [!] " + message + RESET);
    }

    public static void done(String message) {
        System.out.println(GREEN + BOLD + "  [OK] " + message + RESET);
        System.out.println();
    }
}