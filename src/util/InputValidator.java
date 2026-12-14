package util;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class InputValidator {
    private static final Set<String> VALID_SYMBOLS = new HashSet<>(Arrays.asList(
            "APEX", "NOVA", "ZENT", "BOLT",
            "SKYP", "CRST", "NXGN", "GRNA"));

    public static boolean isNonEmptyString(String input) {
        return input != null && !input.trim().isEmpty();
    }

    public static boolean isValidUsername(String username) {
        if (username == null) {
            return false;
        }

        int length = username.trim().length();
        return length >= 3 && length <= 50;
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.trim().length() >= 3;
    }

    public static boolean isPositiveInteger(String input) {
        try {
            return input != null && Integer.parseInt(input.trim()) > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean isPositiveDouble(String input) {
        try {
            return input != null && Double.parseDouble(input.trim()) > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean isValidStockSymbol(String symbol) {
        return symbol != null
                && VALID_SYMBOLS.contains(symbol.trim().toUpperCase());
    }
}