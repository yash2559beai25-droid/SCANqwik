package utility;

public class ConsoleUI {

    public static final String LINE = "========================================";

    private ConsoleUI() {
    }

    public static void banner(String title) {
        System.out.println();
        System.out.println(LINE);
        System.out.println(center(title, LINE.length()));
        System.out.println(LINE);
    }

    public static void welcomeHome() {
        System.out.println();
        System.out.println(LINE);
        System.out.println(center("SCANqwik", LINE.length()));
        System.out.println(center("SMART SHOPPING SYSTEM", LINE.length()));
        System.out.println(LINE);
    }

    public static void productTableHeader() {
        System.out.println();
        System.out.printf("%-10s %-22s %-14s %8s %6s%n", "ID", "NAME", "CATEGORY", "PRICE", "STOCK");
        System.out.println("----------------------------------------------------------------------");
    }

    private static String center(String text, int width) {
        if (text.length() >= width) {
            return text;
        }
        int pad = (width - text.length()) / 2;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < pad; i++) {
            sb.append(' ');
        }
        sb.append(text);
        return sb.toString();
    }
}
