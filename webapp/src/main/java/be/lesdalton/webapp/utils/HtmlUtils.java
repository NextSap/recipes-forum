package be.lesdalton.webapp.utils;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public final class HtmlUtils {

    private HtmlUtils() {
    }

    // Escapes user input before writing it in a JSP (prevents XSS)
    public static String escape(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    // To translate the status in french
    public static String formatStatusLabel(String status) {
        if (status == null) return "";

        return switch (status.toUpperCase()) {
            case "DRAFT" -> "Brouillon";
            case "TO_VALIDATE" -> "À valider";
            case "PUBLISHED" -> "Publiée";
            case "REJECTED" -> "Refusée";
            case "ARCHIVED" -> "Archivée";
            default -> status;
        };
    }

    // To attribute the right CSS rule depending on the status
    public static String formatStatusCss(String status) {
        if (status == null) return "";

        return switch (status.toUpperCase()) {
            case "DRAFT" -> "status-badge--draft";
            case "TO_VALIDATE" -> "status-badge--pending";
            case "PUBLISHED" -> "status-badge--published";
            case "REJECTED" -> "status-badge--rejected";
            case "ARCHIVED" -> "status-badge--archived";
            default -> "";
        };
    }

    // To keep the same filters through the pages
    public static String buildPageUrl(String baseUrl, Map<String, String[]> params, int targetPage) {
        StringBuilder sb = new StringBuilder(baseUrl).append('?');
        if (params != null) {
            for (Map.Entry<String, String[]> entry : params.entrySet()) {
                String key = entry.getKey();
                if ("page".equals(key) || entry.getValue() == null) continue;
                for (String value : entry.getValue()) {
                    if (value != null && !value.isBlank()) {
                        sb.append(URLEncoder.encode(key, StandardCharsets.UTF_8))
                                .append('=')
                                .append(URLEncoder.encode(value.trim(), StandardCharsets.UTF_8))
                                .append('&');
                    }
                }
            }
        }

        return sb.append("page=").append(targetPage).toString();
    }
}
