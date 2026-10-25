import com.cakwei.self.defence.academy.ms.Role;
import com.cakwei.self.defence.academy.ms.Session;
import com.cakwei.self.defence.academy.ms.User;
import com.cakwei.self.defence.academy.ms.managers.UserManager;
import com.cakwei.self.defence.academy.ms.utils.PasswordUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class UserManagerTest {

    @TempDir
    Path tempDir;

    private UserManager userManager;
    private Path tempDbPath;

    @BeforeEach
    public void setUp() {
        tempDbPath = tempDir.resolve("TestUsers.txt");
        userManager = new UserManager(tempDbPath);
    }

    @Test
    public void testSuccessfulRegistration() throws IOException {
        User user = userManager.registerUser("john_doe", "john@example.com", "Secret@123", "STUDENT");

        assertNotNull(user);
        assertNotNull(user.getUserId());
        assertEquals("john_doe", user.getUsername());
        assertEquals("john@example.com", user.getEmail());
        assertEquals(Role.STUDENT, user.getRole());
        assertNotNull(user.getCreatedAt());

        // Password should be hashed, not plain text
        assertNotEquals("Secret@123", user.getPassword());
        assertTrue(PasswordUtils.verifyPassword("Secret@123", user.getPassword()));

        // Verify written to database file
        List<User> users = userManager.getAllUsers();
        assertEquals(1, users.size());
        assertEquals("john_doe", users.get(0).getUsername());
    }

    @Test
    public void testDuplicateUsernameThrowsException() throws IOException {
        userManager.registerUser("alice_w", "alice@example.com", "Secret@123", "STUDENT");

        // Attempt duplicate username (case-insensitive)
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            userManager.registerUser("ALICE_W", "different@example.com", "Secret@123", "STUDENT");
        });

        assertTrue(ex.getMessage().contains("already taken"));
    }

    @Test
    public void testDuplicateEmailThrowsException() throws IOException {
        userManager.registerUser("bob_builder", "bob@example.com", "Secret@123", "STUDENT");

        // Attempt duplicate email (case-insensitive)
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            userManager.registerUser("different_user", "BOB@EXAMPLE.COM", "Secret@123", "STUDENT");
        });

        assertTrue(ex.getMessage().contains("already registered"));
    }

    @Test
    public void testInvalidPasswordThrowsException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            userManager.registerUser("valid_user", "valid@example.com", "weak", "STUDENT");
        });

        assertTrue(ex.getMessage().contains("Password must be"));
    }

    @Test
    public void testMultipleUsersPersistedCorrectly() throws IOException {
        userManager.registerUser("user_one", "one@example.com", "Pass#1234", "STUDENT");
        userManager.registerUser("user_two", "two@example.com", "Pass#5678", "STUDENT");

        List<User> users = userManager.getAllUsers();
        assertEquals(2, users.size());
        assertEquals("user_one", users.get(0).getUsername());
        assertEquals("user_two", users.get(1).getUsername());
    }

    @Test
    public void testSessionLoginValidation() throws IOException {
        Session session = Session.getInstance();
        assertThrows(IllegalArgumentException.class, () -> session.logIn(null, "Pass#1234"));
        assertThrows(IllegalArgumentException.class, () -> session.logIn("", "Pass#1234"));
        assertThrows(IllegalArgumentException.class, () -> session.logIn("user", null));
        assertThrows(IllegalArgumentException.class, () -> session.logIn("user", "   "));

        // Non-existent user should return false, not crash
        boolean result = session.logIn("non_existent_user_999999", "Pass#1234");
        assertFalse(result);
    }
}

