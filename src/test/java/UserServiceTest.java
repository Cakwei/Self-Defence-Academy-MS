package com.cakwei.self.defence.academy.ms;

import com.cakwei.self.defence.academy.ms.service.UserService;
import com.cakwei.self.defence.academy.ms.util.PasswordUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class UserServiceTest {

    @TempDir
    Path tempDir;

    private UserService userService;
    private Path tempDbPath;

    @BeforeEach
    public void setUp() {
        tempDbPath = tempDir.resolve("TestUsers.txt");
        userService = new UserService(tempDbPath);
    }

    @Test
    public void testSuccessfulRegistration() throws IOException {
        User user = userService.registerUser("john_doe", "john@example.com", "Secret@123", "STUDENT");

        assertNotNull(user);
        assertNotNull(user.getUserId());
        assertEquals("john_doe", user.getUsername());
        assertEquals("john@example.com", user.getEmail());
        assertEquals("STUDENT", user.getRole());
        assertNotNull(user.getCreatedAt());

        // Password should be hashed, not plain text
        assertNotEquals("Secret@123", user.getPassword());
        assertTrue(PasswordUtils.verifyPassword("Secret@123", user.getPassword()));

        // Verify written to database file
        List<User> users = userService.getAllUsers();
        assertEquals(1, users.size());
        assertEquals("john_doe", users.get(0).getUsername());
    }

    @Test
    public void testDuplicateUsernameThrowsException() throws IOException {
        userService.registerUser("alice_w", "alice@example.com", "Secret@123", "STUDENT");

        // Attempt duplicate username (case-insensitive)
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            userService.registerUser("ALICE_W", "different@example.com", "Secret@123", "STUDENT");
        });

        assertTrue(ex.getMessage().contains("already taken"));
    }

    @Test
    public void testDuplicateEmailThrowsException() throws IOException {
        userService.registerUser("bob_builder", "bob@example.com", "Secret@123", "STUDENT");

        // Attempt duplicate email (case-insensitive)
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            userService.registerUser("different_user", "BOB@EXAMPLE.COM", "Secret@123", "STUDENT");
        });

        assertTrue(ex.getMessage().contains("already registered"));
    }

    @Test
    public void testInvalidPasswordThrowsException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            userService.registerUser("valid_user", "valid@example.com", "weak", "STUDENT");
        });

        assertTrue(ex.getMessage().contains("Password must be"));
    }

    @Test
    public void testMultipleUsersPersistedCorrectly() throws IOException {
        userService.registerUser("user_one", "one@example.com", "Pass#1234", "STUDENT");
        userService.registerUser("user_two", "two@example.com", "Pass#5678", "STUDENT");

        List<User> users = userService.getAllUsers();
        assertEquals(2, users.size());
        assertEquals("user_one", users.get(0).getUsername());
        assertEquals("user_two", users.get(1).getUsername());
    }
}

