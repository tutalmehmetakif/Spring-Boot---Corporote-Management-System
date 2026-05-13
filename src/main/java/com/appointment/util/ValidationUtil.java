package com.appointment.util;

import java.time.LocalDateTime;
import java.util.regex.Pattern;

public class ValidationUtil {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private ValidationUtil() {}

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isNotBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }

    public static boolean isValidTimeRange(LocalDateTime start, LocalDateTime end) {
        return start != null && end != null && end.isAfter(start);
    }

    public static boolean isFutureOrPresent(LocalDateTime dateTime) {
        return dateTime != null && !dateTime.isBefore(LocalDateTime.now());
    }

    public static void requireNotBlank(String value, String fieldName) {
        if (!isNotBlank(value))
            throw new IllegalArgumentException(fieldName + " field cannot be empty.");
    }

    public static void requireValidEmail(String email) {
        if (!isValidEmail(email))
            throw new IllegalArgumentException("Invalid email format: " + email);
    }

    public static void requireValidTimeRange(LocalDateTime start, LocalDateTime end) {
        if (!isValidTimeRange(start, end))
            throw new IllegalArgumentException("End time must be after the start time.");
    }
}