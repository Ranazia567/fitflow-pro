package com.sms.util;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

/** Centralised input-validation helpers. */
public final class Validator {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[\\w._%+\\-]+@[\\w.\\-]+\\.[a-zA-Z]{2,}$");

    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^[+]?[\\d\\s\\-()]{7,15}$");

    private static final Pattern USERNAME_PATTERN =
            Pattern.compile("^[a-zA-Z0-9._\\-]{3,50}$");

    private static final Pattern DATE_PATTERN =
            Pattern.compile("^\\d{4}-\\d{2}-\\d{2}$");

    private Validator() {}

    public static String validateUsername(String value) {
        if (value == null || value.isBlank()) return "Username is required.";
        if (!USERNAME_PATTERN.matcher(value.trim()).matches())
            return "Username must be 3–50 characters (letters, numbers, . _ -).";
        return null;
    }

    public static String validatePassword(String value, boolean required) {
        if (value == null || value.isBlank()) {
            return required ? "Password is required." : null;
        }
        if (value.length() < AppConstants.MIN_PASSWORD_LENGTH)
            return "Password must be at least " + AppConstants.MIN_PASSWORD_LENGTH + " characters.";
        return null;
    }

    public static String validateFullName(String value) {
        if (value == null || value.isBlank()) return "Full name is required.";
        if (value.trim().length() < 2) return "Full name must be at least 2 characters.";
        if (value.trim().length() > 100) return "Full name must be at most 100 characters.";
        return null;
    }

    public static String validateEmail(String value) {
        if (value == null || value.isBlank()) return "Email is required.";
        if (!EMAIL_PATTERN.matcher(value.trim()).matches())
            return "Enter a valid email address.";
        return null;
    }

    public static String validatePhone(String value) {
        if (value == null || value.isBlank()) return null;
        if (!PHONE_PATTERN.matcher(value.trim()).matches())
            return "Enter a valid phone number.";
        return null;
    }

    public static String validateDate(String value, String fieldName, boolean required) {
        if (value == null || value.isBlank()) {
            return required ? fieldName + " is required." : null;
        }
        if (!DATE_PATTERN.matcher(value.trim()).matches())
            return fieldName + " must be in YYYY-MM-DD format.";
        try {
            LocalDate.parse(value.trim());
        } catch (DateTimeParseException e) {
            return fieldName + " is not a valid date.";
        }
        return null;
    }

    public static String validatePositiveDouble(String value, String fieldName, boolean required) {
        if (value == null || value.isBlank()) return required ? fieldName + " is required." : null;
        try {
            double d = Double.parseDouble(value.trim());
            if (d < 0) return fieldName + " cannot be negative.";
        } catch (NumberFormatException e) {
            return fieldName + " must be a valid number.";
        }
        return null;
    }

    public static String validatePositiveInt(String value, String fieldName, boolean required) {
        if (value == null || value.isBlank()) return required ? fieldName + " is required." : null;
        try {
            int i = Integer.parseInt(value.trim());
            if (i < 0) return fieldName + " cannot be negative.";
        } catch (NumberFormatException e) {
            return fieldName + " must be a valid whole number.";
        }
        return null;
    }

    /** Returns BMI from height (cm) and weight (kg), or 0 if invalid. */
    public static double calculateBmi(double heightCm, double weightKg) {
        if (heightCm <= 0 || weightKg <= 0) return 0;
        double heightM = heightCm / 100.0;
        return Math.round((weightKg / (heightM * heightM)) * 10.0) / 10.0;
    }

    public static String validateBodyFat(String value) {
        if (value == null || value.isBlank()) return null;
        try {
            double d = Double.parseDouble(value.trim());
            if (d < 0 || d > 100) return "Body fat must be between 0 and 100%.";
        } catch (NumberFormatException e) {
            return "Body fat must be a valid number.";
        }
        return null;
    }

    public static String validateMeasurement(String value, String fieldName) {
        if (value == null || value.isBlank()) return null;
        try {
            double d = Double.parseDouble(value.trim());
            if (d < 0) return fieldName + " cannot be negative.";
            if (d > 500) return fieldName + " seems unusually large. Please verify.";
        } catch (NumberFormatException e) {
            return fieldName + " must be a valid number.";
        }
        return null;
    }

    public static String validateWeight(String value, boolean required) {
        String base = validatePositiveDouble(value, "Weight", required);
        if (base != null) return base;
        if (value != null && !value.isBlank()) {
            try {
                double w = Double.parseDouble(value.trim());
                if (w > 0 && w < 20) return "Weight must be at least 20 kg.";
                if (w > 500) return "Weight seems unusually high. Please verify.";
            } catch (NumberFormatException ignored) {}
        }
        return null;
    }

    public static String firstError(String... errors) {
        for (String e : errors) if (e != null) return e;
        return null;
    }
}
