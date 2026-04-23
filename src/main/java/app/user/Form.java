package app.user;

import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.Locale;

public enum Form {
    GOSPODIN("gospodin"),
    TOVARISH("tovarish"),
    MILORD("milord");

    private final String displayValue;

    Form(String displayValue) {
        this.displayValue = displayValue;
    }

    public String getDisplayValue() {
        return displayValue;
    }

    @JsonCreator
    public static Form fromString(String rawValue) {
        if (rawValue == null || rawValue.isBlank()) {
            throw new IllegalArgumentException("Form is required");
        }

        String normalized = rawValue.trim().toUpperCase(Locale.ROOT);
        return switch (normalized) {
            case "GOSPODIN", "MR", "SIR", "GENTLEMAN" -> GOSPODIN;
            case "TOVARISH", "COMRADE" -> TOVARISH;
            case "MILORD" -> MILORD;
            default -> throw new IllegalArgumentException("Unsupported form: " + rawValue);
        };
    }
}
