package com.cakwei.self.defence.academy.ms;

import com.cakwei.self.defence.academy.ms.utils.UserValidator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class UserValidatorTest {

    @Test
    public void testValidUsername() {
        assertNull(UserValidator.validateUsername("john_doe"));
        assertNull(UserValidator.validateUsername("user123"));
        assertNull(UserValidator.validateUsername("admin"));
    }

    @Test
    public void testUsernameNullOrEmpty() {
        assertNotNull(UserValidator.validateUsername(null));
        assertNotNull(UserValidator.validateUsername(""));
        assertNotNull(UserValidator.validateUsername("   "));
    }

    @Test
    public void testUsernameTooShortOrTooLong() {
        assertNotNull(UserValidator.validateUsername("ab")); // < 3
        assertNotNull(UserValidator.validateUsername("a_very_long_username_exceeding_limit")); // > 20
    }

    @Test
    public void testUsernameSpecialCharactersAndSpaces() {
        assertNotNull(UserValidator.validateUsername("user name"));
        assertNotNull(UserValidator.validateUsername("user@123"));
        assertNotNull(UserValidator.validateUsername("user,name"));
    }

    @Test
    public void testValidEmail() {
        assertNull(UserValidator.validateEmail("test@example.com"));
        assertNull(UserValidator.validateEmail("user.name+tag@sub.domain.org"));
    }

    @Test
    public void testInvalidEmail() {
        assertNotNull(UserValidator.validateEmail(null));
        assertNotNull(UserValidator.validateEmail(""));
        assertNotNull(UserValidator.validateEmail("not-an-email"));
        assertNotNull(UserValidator.validateEmail("missing@tld"));
        assertNotNull(UserValidator.validateEmail("@nodomain.com"));
    }

    @Test
    public void testValidPassword() {
        assertNull(UserValidator.validatePassword("P@ssw0rd123"));
        assertNull(UserValidator.validatePassword("Strong#Pass1"));
    }

    @Test
    public void testPasswordTooShort() {
        assertNotNull(UserValidator.validatePassword("P@s1"));
    }

    @Test
    public void testPasswordMissingUppercase() {
        String err = UserValidator.validatePassword("p@ssword123");
        assertNotNull(err);
        assertTrue(err.contains("uppercase"));
    }

    @Test
    public void testPasswordMissingLowercase() {
        String err = UserValidator.validatePassword("P@SSWORD123");
        assertNotNull(err);
        assertTrue(err.contains("lowercase"));
    }

    @Test
    public void testPasswordMissingNumber() {
        String err = UserValidator.validatePassword("P@sswordXYZ");
        assertNotNull(err);
        assertTrue(err.contains("number"));
    }

    @Test
    public void testPasswordMissingSpecialChar() {
        String err = UserValidator.validatePassword("Password123");
        assertNotNull(err);
        assertTrue(err.contains("special character"));
    }

    @Test
    public void testNormalizeEmail() {
        assertEquals("user@example.com", UserValidator.normalizeEmail("  USER@EXAMPLE.COM  "));
    }

    @Test
    public void testSanitizeUsername() {
        assertEquals("john_doe", UserValidator.sanitizeUsername("  john_doe  "));
    }
}

