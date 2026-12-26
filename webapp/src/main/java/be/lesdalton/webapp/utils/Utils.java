package be.lesdalton.webapp.utils;

import java.util.ArrayList;
import java.util.List;

public class Utils {
    public static int parsePage(String value) {
        if (value == null || value.isBlank()) return 1;
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Numéro de page invalide");
        }
    }

    public static List<String> splitIngredients(String raw) {
        List<String> result = new ArrayList<>();
        if (raw != null) {
            for (String s : raw.split(",")) {
                if (!s.isBlank()) result.add(s.trim());
            }
        }
        return result;
    }

    public static List<Integer> toIntegers(String[] raw) {
        List<Integer> result = new ArrayList<>();
        if (raw != null) {
            for (String s : raw) {
                try {
                    result.add(Integer.parseInt(s.trim()));
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Identifiant de famille invalide");
                }
            }
        }
        return result;
    }

    public static String escapeHtml(String value) {
        if (value == null) return "";
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#x27;");
    }
}
