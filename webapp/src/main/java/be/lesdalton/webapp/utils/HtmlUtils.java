package be.lesdalton.webapp.utils;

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
}
