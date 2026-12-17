package be.lesdalton.enums;

public enum SortByEnum {
    DATE, TITLE, AUTHOR, VIEWS;

    public static SortByEnum fromString(String value) {
        if (value == null || value.isBlank()) {
            return DATE;
        }
        return valueOf(value.trim().toUpperCase());
    }
}
