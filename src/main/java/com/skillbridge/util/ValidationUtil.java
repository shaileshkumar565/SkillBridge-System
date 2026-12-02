package com.skillbridge.util;

import java.util.regex.Pattern;

/**
 * Server-side input validation and sanitization helpers.
 */
public final class ValidationUtil {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private ValidationUtil() {
    }

    public static String trim(String value) {
        return value == null ? "" : value.trim();
    }

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static boolean isValidEmail(String email) {
        if (isBlank(email) || email.length() > 150) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6 && password.length() <= 72;
    }

    public static Integer parseSemester(String raw) {
        if (isBlank(raw)) {
            return null;
        }
        try {
            int sem = Integer.parseInt(raw.trim());
            return (sem >= 1 && sem <= 10) ? sem : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static Integer parsePositiveInt(String raw) {
        if (isBlank(raw)) {
            return null;
        }
        try {
            int val = Integer.parseInt(raw.trim());
            return val > 0 ? val : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static boolean isValidSkillType(String type) {
        return "TEACH".equalsIgnoreCase(trim(type)) || "LEARN".equalsIgnoreCase(trim(type));
    }

    public static boolean isValidRequestAction(String action) {
        return "ACCEPTED".equalsIgnoreCase(trim(action)) || "REJECTED".equalsIgnoreCase(trim(action));
    }
}
