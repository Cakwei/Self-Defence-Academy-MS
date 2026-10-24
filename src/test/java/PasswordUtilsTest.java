package com.cakwei.self.defence.academy.ms;

import com.cakwei.self.defence.academy.ms.utils.PasswordUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class PasswordUtilsTest {

    @Test
    public void testHashPasswordConsistency() {
        String pass = "SecretPass#123";
        String hash1 = PasswordUtils.hashPassword(pass);
        String hash2 = PasswordUtils.hashPassword(pass);

        assertNotNull(hash1);
        assertEquals(64, hash1.length()); // SHA-256 = 64 characters
        assertEquals(hash1, hash2);
    }

    @Test
    public void testDifferentPasswordsProduceDifferentHashes() {
        String hash1 = PasswordUtils.hashPassword("Password#1");
        String hash2 = PasswordUtils.hashPassword("Password#2");

        assertNotEquals(hash1, hash2);
    }

    @Test
    public void testVerifyPassword() {
        String plain = "MyP@ssw0rd!";
        String hash = PasswordUtils.hashPassword(plain);

        assertTrue(PasswordUtils.verifyPassword(plain, hash));
        assertFalse(PasswordUtils.verifyPassword("WrongPassword", hash));
        assertFalse(PasswordUtils.verifyPassword(null, hash));
        assertFalse(PasswordUtils.verifyPassword(plain, null));
    }

    @Test
    public void testHashPasswordNullThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> PasswordUtils.hashPassword(null));
    }
}

