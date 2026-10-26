package com.cakwei.self.defence.academy.ms.utils;

public class UserValidator {

    private static final String EMAIL_REGEX = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
    private static final String USERNAME_REGEX = "^[a-zA-Z0-9_]+$";

    private UserValidator() {}

    // Validate username: Remove trail/lead ws, pass thru regex    
    public static String validateUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return "Username cannot be empty.";
        }
        String sanitized = username.trim();
        if (sanitized.length() < 3 || sanitized.length() > 20) {
            return "Username must be between 3 and 20 characters.";
        }
        if (!sanitized.matches(USERNAME_REGEX)) {
            return "Username can only contain letters, numbers, and underscores (no spaces or symbols).";
        }
        return null;
    }

    // Validate email address
    public static String validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return "Email cannot be empty.";
        }
        String normalized = email.trim();
        if (!normalized.matches(EMAIL_REGEX)) {
            return "Please enter a valid email address (e.g., user@example.com).";
        }
        return null;
    }

    // Validate password against strength requirements
    public static String validatePassword(String password) {
        if (password == null || password.isEmpty()) {
            return "Password cannot be empty.";
        }
        if (password.length() < 8) {
            return "Password must be at least 8 characters long.";
        }
        // BCrypt only uses the first 72 bytes
        if (password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            return "Password must be at most 72 bytes long.";
        }
        if (!password.matches(".*[A-Z].*")) {
            return "Password must contain at least one uppercase letter (A-Z).";
        }
        if (!password.matches(".*[a-z].*")) {
            return "Password must contain at least one lowercase letter (a-z).";
        }
        if (!password.matches(".*[0-9].*")) {
            return "Password must contain at least one number (0-9).";
        }
        if (!password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*")) {
            return "Password must contain at least one special character (e.g. !@#$%^&*).";
        }
        return null;
    }

    // Sanitizes username by trimming leading and trailing whitespace
    public static String sanitizeUsername(String username) {
        return username == null ? "" : username.trim();
    }

    // Normalizes email to trimmed lower case
    public static String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }
}

