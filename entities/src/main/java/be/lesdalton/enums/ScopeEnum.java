package be.lesdalton.enums;

public enum ScopeEnum {
    PUBLIC,
    MINE,
    STAFF;

    public static ScopeEnum fromString(String value) {
        if (value == null || value.isBlank()) {
            return PUBLIC;
        }
        return valueOf(value.trim().toUpperCase());
    }
}
