package utility;

/**
 * Product-ID and name helpers.
 * Shows String pool, immutability, comparison, search, manipulation, formatting.
 */
public class StringTools {

    private StringTools() {
    }

    /**
     * Normalizes a barcode. intern() puts the value in the String pool so later
     * interned IDs can be compared with == as well as equals().
     */
    public static String normalizeBarcode(String raw) {
        if (raw == null) {
            return "";
        }
        String trimmed = raw.trim();
        // Strings are immutable: trim() returns a NEW object; intern() may reuse pool
        return trimmed.intern();
    }

    public static boolean sameBarcode(String typed, String stored) {
        String a = normalizeBarcode(typed);
        String b = normalizeBarcode(stored);
        boolean poolEqual = a == b;          // true after intern() if text is the same
        boolean contentEqual = a.equals(b);  // always compares characters
        return poolEqual && contentEqual;
    }

    public static boolean nameContains(String productName, String query) {
        if (productName == null || query == null) {
            return false;
        }
        String haystack = productName.toLowerCase();
        String needle = query.trim().toLowerCase();
        return haystack.indexOf(needle) >= 0; // String searching
    }

    public static String displayName(String name) {
        if (name == null || name.isEmpty()) {
            return "";
        }
        String trimmed = name.trim();
        String first = trimmed.substring(0, 1).toUpperCase();
        String rest = trimmed.length() > 1 ? trimmed.substring(1) : "";
        return first + rest;
    }

    public static String money(double amount) {
        return String.format("Rs. %.2f", amount);
    }
}
