package com.shapeinvoice.service;

import java.util.Locale;

public final class InputSanitizer {

    private InputSanitizer() {
    }

    public static String cleanRequired(String rawInput, String fieldName) {
        if (rawInput == null || rawInput.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be null or blank.");
        }
        return rawInput.strip();
    }

    public static String cleanOptional(String rawInput, String defaultValue) {
        if (rawInput == null || rawInput.isBlank()) {
            return defaultValue;
        }
        return rawInput.strip();
    }

    public static String normalizeEmail(String rawEmail) {
        String cleaned = cleanRequired(rawEmail, "Customer email").toLowerCase(Locale.ROOT);
        if (!cleaned.contains("@") || !cleaned.contains(".")) {
            throw new IllegalArgumentException("Invalid email address: " + cleaned);
        }
        return cleaned;
    }
}
