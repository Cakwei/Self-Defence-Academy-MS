package com.cakwei.self.defence.academy.ms.utils;

public class RevenueValidator {

    private RevenueValidator() {}

    // Validates a free-text CSV field. Returns an error message, or null if valid.
    public static String validateText(String fieldName, String value) {
        if (value == null || value.trim().isEmpty()) {
            return fieldName + " cannot be empty.";
        }
        if (value.indexOf(',') >= 0) {
            return fieldName + " must not contain commas.";
        }
        if (value.indexOf('\n') >= 0 || value.indexOf('\r') >= 0) {
            return fieldName + " must not contain line breaks.";
        }
        return null;
    }

    // Validates every free-text field of a revenue record. Returns first error found, or null.
    public static String validateRecord(String registrationId, String studentName, String className) {
        String error = validateText("Registration ID", registrationId);
        if (error != null) return error;
        error = validateText("Student name", studentName);
        if (error != null) return error;
        return validateText("Class name", className);
    }
}

