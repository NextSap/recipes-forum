package be.lesdalton.enums;

public enum SortDirectionEnum {
    ASC, DESC;

    public static SortDirectionEnum fromString(String value) {
        if (value == null || value.isBlank()) {
            return DESC;
        }
        return valueOf(value.trim().toUpperCase());
    }
}