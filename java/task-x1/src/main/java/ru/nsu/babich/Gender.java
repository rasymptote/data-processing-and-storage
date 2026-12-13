package ru.nsu.babich;

public enum Gender {
    MALE,
    FEMALE,
    UNKNOWN;

    public static Gender from(String raw) {
        if (raw == null || raw.isBlank()) {
            return UNKNOWN;
        }
        return switch (raw.trim().toLowerCase()) {
            case "male", "m" -> MALE;
            case "female", "f" -> FEMALE;
            default -> UNKNOWN;
        };
    }
}
