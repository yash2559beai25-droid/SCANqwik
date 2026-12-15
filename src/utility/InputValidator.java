package utility;

import exceptions.InvalidInputException;

/**
 * Static helpers for console input.
 * Wrapper classes + autoboxing / unboxing (Integer, Double, Boolean, Character).
 */
public class InputValidator {

    private InputValidator() {
    }

    public static void requireNonEmpty(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidInputException(fieldName + " cannot be empty.");
        }
    }

    public static boolean isValidUsername(String username) {
        if (username == null || username.length() < 3 || username.length() > 20) {
            return false;
        }
        Character first = Character.valueOf(username.charAt(0)); // wrapping
        if (!Character.isLetter(first.charValue())) {
            return false;
        }
        for (int i = 0; i < username.length(); i++) {
            char ch = username.charAt(i);
            if (!Character.isLetterOrDigit(ch) && ch != '_') {
                return false;
            }
        }
        return true;
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 4;
    }

    public static boolean isValidEmail(String email) {
        return email != null && email.contains("@") && email.contains(".");
    }

    public static boolean isValidPhone(String phone) {
        if (phone == null || phone.length() != 10) {
            return false;
        }
        for (int i = 0; i < phone.length(); i++) {
            if (!Character.isDigit(phone.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    public static int parsePositiveInt(String text, String fieldName) {
        requireNonEmpty(text, fieldName);
        try {
            Integer value = Integer.valueOf(text.trim()); // autoboxing from int happens inside valueOf
            int unboxed = value; // unboxing
            if (unboxed <= 0) {
                throw new InvalidInputException(fieldName + " must be a positive whole number.");
            }
            return unboxed;
        } catch (NumberFormatException e) {
            throw new InvalidInputException(fieldName + " must be a whole number.");
        }
    }

    public static double parsePositiveDouble(String text, String fieldName) {
        requireNonEmpty(text, fieldName);
        try {
            Double value = Double.valueOf(text.trim());
            double unboxed = value.doubleValue();
            if (unboxed <= 0) {
                throw new InvalidInputException(fieldName + " must be greater than zero.");
            }
            return unboxed;
        } catch (NumberFormatException e) {
            throw new InvalidInputException(fieldName + " must be a number.");
        }
    }

    public static int parseMenuChoice(String text, int min, int max) {
        try {
            Integer choice = Integer.valueOf(text.trim());
            if (choice.intValue() < min || choice.intValue() > max) {
                throw new InvalidInputException("Please enter a number between " + min + " and " + max + ".");
            }
            return choice;
        } catch (NumberFormatException e) {
            throw new InvalidInputException("Please enter a valid menu number.");
        }
    }

    public static Boolean parseYesNo(String text) {
        requireNonEmpty(text, "Answer");
        String t = text.trim();
        if (t.equalsIgnoreCase("Y") || t.equalsIgnoreCase("YES")) {
            return Boolean.TRUE;
        }
        if (t.equalsIgnoreCase("N") || t.equalsIgnoreCase("NO")) {
            return Boolean.FALSE;
        }
        throw new InvalidInputException("Please type Y or N.");
    }
}
