package com.cakwei.self.defence.academy.ms.utils;

import at.favre.lib.crypto.bcrypt.BCrypt;

public class PasswordUtils {

    private static final int BCRYPT_COST = 12;

    private PasswordUtils() {}

    // Hashes a plain text password with BCrypt
    public static String hashPassword(String plainPassword) {
        if (plainPassword == null) {
            throw new IllegalArgumentException("Password cannot be null");
        }
        return BCrypt.withDefaults().hashToString(BCRYPT_COST, plainPassword.toCharArray());
    }

    // Verifies if a plain text password matches given BCrypt hash
    public static boolean verifyPassword(String plainPassword, String hashedPassword) {
        if (plainPassword == null || hashedPassword == null) {
            return false;
        }
        try {
            return BCrypt.verifyer().verify(plainPassword.toCharArray(), hashedPassword).verified;
        } catch (RuntimeException e) {
            // Malformed hash or unsupported input
            return false;
        }
    }
}
