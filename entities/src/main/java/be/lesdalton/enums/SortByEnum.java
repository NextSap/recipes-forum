package be.lesdalton.enums;

public enum SortByEnum {
    PUBLICATION_DATE, CREATION_DATE, TITLE, AUTHOR, VIEWS;

    public static SortByEnum fromString(String value) {
        if (value == null || value.isBlank()) {
            return PUBLICATION_DATE;
        }
        return valueOf(value.trim().toUpperCase());
    }
}
