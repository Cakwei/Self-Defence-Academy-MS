package com.cakwei.self.defence.academy.ms;

import com.cakwei.self.defence.academy.ms.managers.UserManager;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Report and service layer for managing and reporting on registered students.
 */
public class StudentReport extends Report {

    public static final Path DEFAULT_DB_PATH = Path.of("src/main/java/com/cakwei/self/defence/academy/ms/db/Users.txt");

    private final UserManager userManager;
    private String searchFilter;
    private List<User> filteredStudents;
    private int totalStudents;

    public StudentReport() {
        this(new UserManager(DEFAULT_DB_PATH));
    }

    public StudentReport(UserManager userManager) {
        super("Registered Students Report");
        this.userManager = (userManager != null) ? userManager : new UserManager(DEFAULT_DB_PATH);
        this.filteredStudents = new ArrayList<>();
        this.totalStudents = 0;
    }

    public void setSearchFilter(String searchFilter) {
        this.searchFilter = (searchFilter != null) ? searchFilter.trim().toLowerCase() : null;
    }

    public String getSearchFilter() {
        return searchFilter;
    }

    public UserManager getUserManager() {
        return userManager;
    }

    public List<User> getFilteredStudents() {
        return filteredStudents;
    }

    public int getTotalStudents() {
        return totalStudents;
    }

    @Override
    public void generate() {
        filteredStudents = new ArrayList<>();
        totalStudents = 0;

        List<User> allUsers;
        try {
            allUsers = userManager.getAllUsers();
        } catch (IOException e) {
            System.err.println("Failed to load users for StudentReport: " + e.getMessage());
            allUsers = new ArrayList<>();
        }

        for (User user : allUsers) {
            if (user.getRole() != Role.STUDENT) {
                continue;
            }
            totalStudents++;

            if (searchFilter != null && !searchFilter.isEmpty()) {
                String id = user.getUserId() != null ? user.getUserId().toLowerCase() : "";
                String username = user.getUsername() != null ? user.getUsername().toLowerCase() : "";
                String email = user.getEmail() != null ? user.getEmail().toLowerCase() : "";
                if (!id.contains(searchFilter) && !username.contains(searchFilter) && !email.contains(searchFilter)) {
                    continue;
                }
            }

            filteredStudents.add(user);
        }
    }

    @Override
    public String[] getColumnNames() {
        return new String[]{"Student ID", "Username", "Email", "Created At"};
    }

    @Override
    public Object[][] getTableData() {
        Object[][] data = new Object[filteredStudents.size()][4];
        for (int i = 0; i < filteredStudents.size(); i++) {
            User u = filteredStudents.get(i);
            data[i][0] = u.getUserId();
            data[i][1] = u.getUsername();
            data[i][2] = u.getEmail();
            data[i][3] = u.getCreatedAt();
        }
        return data;
    }

    @Override
    public String getSummaryText() {
        return String.format("Total Registered Students: %d (Showing: %d)", totalStudents, filteredStudents.size());
    }

    public List<User> loadAllStudents() {
        List<User> students = new ArrayList<>();
        try {
            for (User u : userManager.getAllUsers()) {
                if (u.getRole() == Role.STUDENT) {
                    students.add(u);
                }
            }
        } catch (IOException e) {
            System.err.println("Failed to load students: " + e.getMessage());
        }
        return students;
    }

    public User addStudent(String username, String email, String plainPassword)
            throws IOException, IllegalArgumentException {
        return userManager.registerUser(username, email, plainPassword, Role.STUDENT);
    }

    public User updateStudent(String userId, String username, String email)
            throws IOException, IllegalArgumentException {
        verifyIsStudent(userId);
        return userManager.updateUser(userId, username, email, Role.STUDENT);
    }

    public boolean deleteStudent(String userId) throws IOException {
        verifyIsStudent(userId);
        return userManager.deleteUser(userId);
    }

    private void verifyIsStudent(String userId) throws IOException {
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("Student ID cannot be empty.");
        }
        for (User u : userManager.getAllUsers()) {
            if (userId.equalsIgnoreCase(u.getUserId())) {
                if (u.getRole() != Role.STUDENT) {
                    throw new IllegalArgumentException("Target user is not a student (Role: " + u.getRole() + ").");
                }
                return;
            }
        }
    }
}
