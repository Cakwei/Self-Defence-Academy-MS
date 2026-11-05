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

    @Test
    public void testGetAllUsersMissingFileReturnsEmpty() throws IOException {
        assertTrue(userManager.getAllUsers().isEmpty());
    }

    @Test
    public void testRegisterRejectsCommaInUsernameAndEmail() {
        assertThrows(IllegalArgumentException.class,
                () -> userManager.registerUser("bad,name", "ok@example.com", "Secret@123", "STUDENT"));
        assertThrows(IllegalArgumentException.class,
                () -> userManager.registerUser("good_name", "bad,mail@example.com", "Secret@123", "STUDENT"));
        assertFalse(java.nio.file.Files.exists(tempDbPath));
    }

    @Test
    public void testPasswordWithCommaCanBeRegisteredAndLoggedIn() throws IOException {
        userManager.registerUser("comma_user", "comma@example.com", "Sec,ret@123", "STUDENT");

        List<User> users = userManager.getAllUsers();
        assertEquals(1, users.size());
        assertTrue(PasswordUtils.verifyPassword("Sec,ret@123", users.get(0).getPassword()));
    }

    @Test
    public void testPasswordOver72BytesRejected() {
        String longPassword = "Aa1!" + "x".repeat(70);
        assertThrows(IllegalArgumentException.class,
                () -> userManager.registerUser("long_pw", "long@example.com", longPassword, "STUDENT"));
    }

    @Test
    public void testUnknownRoleStringFallsBackToStudent() throws IOException {
        User u = userManager.registerUser("role_user", "role@example.com", "Secret@123", "NOPE");
        assertEquals(Role.STUDENT, u.getRole());
        assertEquals(Role.STUDENT, userManager.registerUser("role_two", "role2@example.com", "Secret@123", (String) null).getRole());
    }

    @Test
    public void testHeaderWrittenOnlyOnce() throws IOException {
        userManager.registerUser("user_one", "one@example.com", "Pass#1234", "STUDENT");
        userManager.registerUser("user_two", "two@example.com", "Pass#5678", "STUDENT");

        long headers = java.nio.file.Files.readAllLines(tempDbPath).stream()
                .filter(l -> l.startsWith("userId,")).count();
        assertEquals(1, headers);
    }

    @Test
    public void testDeleteUser() throws IOException {
        User u = userManager.registerUser("del_user", "del@example.com", "Secret@123", "STUDENT");
        userManager.registerUser("keep_user", "keep@example.com", "Secret@123", "STUDENT");

        assertFalse(userManager.deleteUser(null));
        assertFalse(userManager.deleteUser("  "));
        assertFalse(userManager.deleteUser("missing-id"));
        assertTrue(userManager.deleteUser(u.getUserId()));

        List<User> users = userManager.getAllUsers();
        assertEquals(1, users.size());
        assertEquals("keep_user", users.get(0).getUsername());
    }

    @Test
    public void testUpdateUserChangesFieldsAndKeepsPassword() throws IOException {
        User u = userManager.registerUser("old_name", "old@example.com", "Secret@123", "STUDENT");

        User updated = userManager.updateUser(u.getUserId(), "new_name", "NEW@example.com", Role.INSTRUCTOR);

        assertEquals("new_name", updated.getUsername());
        assertEquals("new@example.com", updated.getEmail());
        assertEquals(Role.INSTRUCTOR, updated.getRole());
        assertEquals(u.getPassword(), updated.getPassword());
        assertEquals(u.getCreatedAt(), updated.getCreatedAt());
        assertEquals("new_name", userManager.getAllUsers().get(0).getUsername());
    }

    @Test
    public void testUpdateUserNullRoleKeepsExistingRole() throws IOException {
        User u = userManager.registerUser("role_keep", "keep@example.com", "Secret@123", "INSTRUCTOR");
        User updated = userManager.updateUser(u.getUserId(), "role_keep", "keep@example.com", null);
        assertEquals(Role.INSTRUCTOR, updated.getRole());
    }

    @Test
    public void testUpdateUserRejectsDuplicatesAndUnknownId() throws IOException {
        User a = userManager.registerUser("user_a", "a@example.com", "Secret@123", "STUDENT");
        userManager.registerUser("user_b", "b@example.com", "Secret@123", "STUDENT");

        assertThrows(IllegalArgumentException.class,
                () -> userManager.updateUser(a.getUserId(), "USER_B", "a@example.com", null));
        assertThrows(IllegalArgumentException.class,
                () -> userManager.updateUser(a.getUserId(), "user_a", "B@example.com", null));
        assertThrows(IllegalArgumentException.class,
                () -> userManager.updateUser("missing-id", "user_c", "c@example.com", null));
        assertThrows(IllegalArgumentException.class,
                () -> userManager.updateUser(" ", "user_c", "c@example.com", null));
        assertThrows(IllegalArgumentException.class,
                () -> userManager.updateUser(a.getUserId(), "bad,name", "a@example.com", null));
    }

    @Test
    public void testUpdateUserKeepingOwnUsernameAndEmailIsAllowed() throws IOException {
        User a = userManager.registerUser("user_a", "a@example.com", "Secret@123", "STUDENT");
        assertDoesNotThrow(() -> userManager.updateUser(a.getUserId(), "user_a", "a@example.com", Role.ADMIN));
    }

    @Test
    public void testGetAllUsersSkipsBlankAndMalformedLines() throws IOException {
        User u = userManager.registerUser("good_user", "good@example.com", "Secret@123", "STUDENT");
        java.nio.file.Files.writeString(tempDbPath, System.lineSeparator() + "garbage,line" + System.lineSeparator(),
                java.nio.file.StandardOpenOption.APPEND);

        List<User> users = userManager.getAllUsers();
        assertEquals(1, users.size());
        assertEquals(u.getUserId(), users.get(0).getUserId());
    }

    @Test
    public void testIsUsernameAndEmailTakenCaseInsensitive() throws IOException {
        userManager.registerUser("case_user", "case@example.com", "Secret@123", "STUDENT");
        assertTrue(userManager.isUsernameTaken("CASE_USER"));
        assertTrue(userManager.isEmailTaken("CASE@EXAMPLE.COM"));
        assertFalse(userManager.isUsernameTaken("other"));
        assertFalse(userManager.isEmailTaken("other@example.com"));
    }

    @Test
    public void testGetUserByIdAndUsername() throws IOException {
        User u = userManager.registerUser("profile_user", "profile@example.com", "Secret@123", "STUDENT");
        User byId = userManager.getUserById(u.getUserId());
        assertNotNull(byId);
        assertEquals("profile_user", byId.getUsername());

        User byUsername = userManager.getUserByUsername("PROFILE_USER");
        assertNotNull(byUsername);
        assertEquals(u.getUserId(), byUsername.getUserId());

        assertNull(userManager.getUserById("NON_EXISTENT"));
        assertNull(userManager.getUserByUsername("NON_EXISTENT"));
    }

    @Test
    public void testChangePasswordSuccess() throws IOException {
        User u = userManager.registerUser("pwd_user", "pwd@example.com", "OldSecret@123", "STUDENT");

        boolean changed = userManager.changePassword(u.getUserId(), "OldSecret@123", "NewSecret@456");
        assertTrue(changed);

        User updated = userManager.getUserById(u.getUserId());
        assertTrue(PasswordUtils.verifyPassword("NewSecret@456", updated.getPassword()));
        assertFalse(PasswordUtils.verifyPassword("OldSecret@123", updated.getPassword()));
    }

    @Test
    public void testChangePasswordWrongOldPasswordThrows() throws IOException {
        User u = userManager.registerUser("wrong_old", "wrong@example.com", "OldSecret@123", "STUDENT");

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            userManager.changePassword(u.getUserId(), "WrongOldPass@123", "NewSecret@456");
        });
        assertTrue(ex.getMessage().contains("incorrect"));
    }

    @Test
    public void testChangePasswordWeakNewPasswordThrows() throws IOException {
        User u = userManager.registerUser("weak_new", "weak@example.com", "OldSecret@123", "STUDENT");

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            userManager.changePassword(u.getUserId(), "OldSecret@123", "weak");
        });
        assertTrue(ex.getMessage().contains("at least 8 characters"));
    }

    @Test
    public void testUpdateEmailSuccessAndValidation() throws IOException {
        User u1 = userManager.registerUser("email_u1", "u1@example.com", "Secret@123", "STUDENT");
        User u2 = userManager.registerUser("email_u2", "u2@example.com", "Secret@123", "STUDENT");

        // Success
        User updated = userManager.updateEmail(u1.getUserId(), "new_u1@example.com");
        assertNotNull(updated);
        assertEquals("new_u1@example.com", updated.getEmail());
        assertEquals("new_u1@example.com", userManager.getUserById(u1.getUserId()).getEmail());

        // Duplicate email throws
        assertThrows(IllegalArgumentException.class, () -> {
            userManager.updateEmail(u1.getUserId(), "u2@example.com");
        });

        // Invalid format throws
        assertThrows(IllegalArgumentException.class, () -> {
            userManager.updateEmail(u1.getUserId(), "not-an-email");
        });
    }
}

