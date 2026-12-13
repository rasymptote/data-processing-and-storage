package ru.nsu.babich;

import java.util.Objects;

public record Relative(String value, Gender gender) {

    public Relative {
        Objects.requireNonNull(value, "value");
        if (gender == null) {
            gender = Gender.UNKNOWN;
        }
    }

    public static Relative of(String value) {
        return of(value, Gender.UNKNOWN);
    }

    public static Relative of(String value, Gender gender) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return new Relative(value.trim().replaceAll("\\s+", " "), gender == null ? Gender.UNKNOWN : gender);
    }

    public boolean isId() {
        if (value.startsWith("SYN_")) {
            return true;
        }
        if (value.length() < 2 || value.charAt(0) != 'P') {
            return false;
        }
        for (int i = 1; i < value.length(); i++) {
            if (!Character.isDigit(value.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    public Relative withGender(Gender gender) {
        if (gender == null || gender == Gender.UNKNOWN || this.gender != Gender.UNKNOWN) {
            return this;
        }
        return new Relative(value, gender);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Relative relative)) {
            return false;
        }
        return value.equals(relative.value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }
}
