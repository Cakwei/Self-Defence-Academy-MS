package com.cakwei.self.defence.academy.ms.managers;

import com.cakwei.self.defence.academy.ms.Role;
import com.cakwei.self.defence.academy.ms.User;
import com.cakwei.self.defence.academy.ms.utils.PasswordUtils;
import com.cakwei.self.defence.academy.ms.utils.UserValidator;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class UserManager {

    public static final Path DEFAULT_DB_PATH = Path.of("src/main/java/com/cakwei/self/defence/academy/ms/db/Users.txt");
    private static final String CSV_HEADER = "userId,username,email,passwordHash,role,createdAt";

    private final Path dbPath;

    public UserManager() {
        this(DEFAULT_DB_PATH);
    }

    public UserManager(Path dbPath) {
        this.dbPath = dbPath;
    }

    public Path getDbPath() {
        return dbPath;
    }

    
    // Registers a new user with string role
    public User registerUser(String rawUsername, String rawEmail, String plainPassword, String role)
            throws IllegalArgumentException, IOException {
        Role assignedRole;
        try {
            assignedRole = (role != null) ? Role.valueOf(role.trim().toUpperCase()) : Role.STUDENT;
        } catch (IllegalArgumentException e) {
            assignedRole = Role.STUDENT;
        }
        return registerUser(rawUsername, rawEmail, plainPassword, assignedRole);
    }

    // Registers a new user with validation, uniqueness checks, password hashing, and file persistence
    public User registerUser(String rawUsername, String rawEmail, String plainPassword, Role role)
            throws IllegalArgumentException, IOException {

        // Validation
        String usernameError = UserValidator.validateUsername(rawUsername);
        if (usernameError != null) {
            throw new IllegalArgumentException(usernameError);
        }

        String emailError = UserValidator.validateEmail(rawEmail);
        if (emailError != null) {
            throw new IllegalArgumentException(emailError);
        }

        String passwordError = UserValidator.validatePassword(plainPassword);
        if (passwordError != null) {
            throw new IllegalArgumentException(passwordError);
        }

        String username = UserValidator.sanitizeUsername(rawUsername);
        String email = UserValidator.normalizeEmail(rawEmail);

        // Uniqueness check
        if (isUsernameTaken(username)) {
            throw new IllegalArgumentException("Username '" + username + "' is already taken.");
        }

        if (isEmailTaken(email)) {
            throw new IllegalArgumentException("Email '" + email + "' is already registered.");
        }

        // User object creation
        String userId = UUID.randomUUID().toString();
        String hashedPassword = PasswordUtils.hashPassword(plainPassword);
        String createdAt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        Role assignedRole = (role != null) ? role : Role.STUDENT;
        User user = User.create(userId, username, email, hashedPassword, assignedRole, createdAt);

        // Persistence store
        saveUser(user);

        return user;
    }

    public boolean isUsernameTaken(String username) throws IOException {
        String sanitized = UserValidator.sanitizeUsername(username);
        for (User u : getAllUsers()) {
            if (u.getUsername().equalsIgnoreCase(sanitized)) {
                return true;
            }
        }
        return false;
    }

    public boolean isEmailTaken(String email) throws IOException {
        String normalized = UserValidator.normalizeEmail(email);
        for (User u : getAllUsers()) {
            if (u.getEmail().equalsIgnoreCase(normalized)) {
                return true;
            }
        }
        return false;
    }

    public List<User> getAllUsers() throws IOException {
        List<User> users = new ArrayList<>();
        if (!Files.exists(dbPath)) {
            return users;
        }

        List<String> lines = Files.readAllLines(dbPath);
        for (String line : lines) {
            if (line.isBlank()) continue;
            String[] parts = line.split(",");
            if (parts.length >= 6) {
                // Skip header | first row
                if (parts[0].equalsIgnoreCase("userId") || parts[1].equalsIgnoreCase("username")) {
                    continue;
                }
                User u = User.fromCsvLine(line);
                if (u != null) {
                    users.add(u);
                }
            }
        }
        return users;
    }

    public boolean deleteUser(String userId) throws IOException {
        if (userId == null || userId.isBlank()) {
            return false;
        }
        List<User> users = getAllUsers();
        boolean removed = users.removeIf(u -> userId.equalsIgnoreCase(u.getUserId()));
        if (removed) {
            saveAllUsers(users);
        }
        return removed;
    }

    public boolean updateUser(User updatedUser) throws IOException {
        if (updatedUser == null || updatedUser.getUserId() == null) {
            return false;
        }
        List<User> users = getAllUsers();
        boolean found = false;
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getUserId().equalsIgnoreCase(updatedUser.getUserId())) {
                users.set(i, updatedUser);
                found = true;
                break;
            }
        }
        if (found) {
            saveAllUsers(users);
        }
        return found;
    }

    public User updateUser(String userId, String rawUsername, String rawEmail, Role newRole) throws IOException {
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("User ID cannot be empty.");
        }

        String usernameError = UserValidator.validateUsername(rawUsername);
        if (usernameError != null) {
            throw new IllegalArgumentException(usernameError);
        }

        String emailError = UserValidator.validateEmail(rawEmail);
        if (emailError != null) {
            throw new IllegalArgumentException(emailError);
        }

        String sanitizedUsername = UserValidator.sanitizeUsername(rawUsername);
        String normalizedEmail = UserValidator.normalizeEmail(rawEmail);

        List<User> users = getAllUsers();
        User existingUser = null;
        int targetIndex = -1;

        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            if (u.getUserId().equalsIgnoreCase(userId)) {
                existingUser = u;
                targetIndex = i;
            } else {
                if (u.getUsername().equalsIgnoreCase(sanitizedUsername)) {
                    throw new IllegalArgumentException("Username '" + sanitizedUsername + "' is already taken.");
                }
                if (u.getEmail().equalsIgnoreCase(normalizedEmail)) {
                    throw new IllegalArgumentException("Email '" + normalizedEmail + "' is already registered.");
                }
            }
        }

        if (existingUser == null) {
            throw new IllegalArgumentException("User with ID " + userId + " was not found.");
        }

        Role assignedRole = (newRole != null) ? newRole : existingUser.getRole();
        User updated = User.create(
            existingUser.getUserId(),
            sanitizedUsername,
            normalizedEmail,
            existingUser.getPassword(),
            assignedRole,
            existingUser.getCreatedAt()
        );

        users.set(targetIndex, updated);
        saveAllUsers(users);
        return updated;
    }

    public User getUserById(String userId) throws IOException {
        if (userId == null || userId.isBlank()) {
            return null;
        }
        for (User u : getAllUsers()) {
            if (u.getUserId().equalsIgnoreCase(userId.trim())) {
                return u;
            }
        }
        return null;
    }

    public User getUserByUsername(String username) throws IOException {
        if (username == null || username.isBlank()) {
            return null;
        }
        String sanitized = UserValidator.sanitizeUsername(username);
        for (User u : getAllUsers()) {
            if (u.getUsername().equalsIgnoreCase(sanitized)) {
                return u;
            }
        }
        return null;
    }

    public boolean changePassword(String userId, String oldPlainPassword, String newPlainPassword) throws IOException {
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("User ID cannot be empty.");
        }
        if (oldPlainPassword == null || oldPlainPassword.isEmpty()) {
            throw new IllegalArgumentException("Current password cannot be empty.");
        }
        String passwordError = UserValidator.validatePassword(newPlainPassword);
        if (passwordError != null) {
            throw new IllegalArgumentException(passwordError);
        }

        List<User> users = getAllUsers();
        int targetIndex = -1;
        User targetUser = null;

        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            if (u.getUserId().equalsIgnoreCase(userId.trim())) {
                targetUser = u;
                targetIndex = i;
                break;
            }
        }

        if (targetUser == null) {
            throw new IllegalArgumentException("User was not found.");
        }

        if (!PasswordUtils.verifyPassword(oldPlainPassword, targetUser.getPassword())) {
            throw new IllegalArgumentException("Current password is incorrect.");
        }

        if (oldPlainPassword.equals(newPlainPassword)) {
            throw new IllegalArgumentException("New password cannot be the same as your current password.");
        }

        String newHash = PasswordUtils.hashPassword(newPlainPassword);
        User updated = User.create(
                targetUser.getUserId(),
                targetUser.getUsername(),
                targetUser.getEmail(),
                newHash,
                targetUser.getRole(),
                targetUser.getCreatedAt()
        );

        users.set(targetIndex, updated);
        saveAllUsers(users);
        return true;
    }

    public User updateEmail(String userId, String rawEmail) throws IOException {
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("User ID cannot be empty.");
        }
        String emailError = UserValidator.validateEmail(rawEmail);
        if (emailError != null) {
            throw new IllegalArgumentException(emailError);
        }

        String normalizedEmail = UserValidator.normalizeEmail(rawEmail);
        List<User> users = getAllUsers();
        int targetIndex = -1;
        User targetUser = null;

        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            if (u.getUserId().equalsIgnoreCase(userId.trim())) {
                targetUser = u;
                targetIndex = i;
            } else if (u.getEmail().equalsIgnoreCase(normalizedEmail)) {
                throw new IllegalArgumentException("Email '" + normalizedEmail + "' is already registered to another account.");
            }
        }

        if (targetUser == null) {
            throw new IllegalArgumentException("User was not found.");
        }

        User updated = User.create(
                targetUser.getUserId(),
                targetUser.getUsername(),
                normalizedEmail,
                targetUser.getPassword(),
                targetUser.getRole(),
                targetUser.getCreatedAt()
        );

        users.set(targetIndex, updated);
        saveAllUsers(users);
        return updated;
    }

    public void saveAllUsers(List<User> users) throws IOException {
        if (dbPath.getParent() != null && !Files.exists(dbPath.getParent())) {
            Files.createDirectories(dbPath.getParent());
        }
        StringBuilder sb = new StringBuilder(CSV_HEADER).append(System.lineSeparator());
        for (User u : users) {
            sb.append(u.toCsvLine());
        }
        Files.writeString(dbPath, sb.toString(), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }

    private void saveUser(User user) throws IOException {
        if (dbPath.getParent() != null && !Files.exists(dbPath.getParent())) {
            Files.createDirectories(dbPath.getParent());
        }
        if (!Files.exists(dbPath)) {
            Files.writeString(dbPath, CSV_HEADER + System.lineSeparator(), StandardOpenOption.CREATE);
        }
        Files.writeString(dbPath, user.toCsvLine(), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }
}

