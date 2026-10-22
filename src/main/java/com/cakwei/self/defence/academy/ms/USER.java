package com.cakwei.self.defence.academy.ms;

import com.cakwei.self.defence.academy.ms.ui.NavigationManager;

public abstract class User {
    protected String userId;
    protected String username;
    protected String email;
    protected String password;
    protected Role role;
    protected String createdAt;

    // Constructor
    public User() {
    }

    public User(String userId, String username, String email, String password, Role role, String createdAt) {
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.password = password;
        this.role = role;
        this.createdAt = createdAt;
    }


    // Abstract func: Each role subclass display own respective dashboard
    public NavigationPage getDashboardRoute() {
        Role role = this.role;   
        return switch (role) {
            case ADMIN -> NavigationPage.ADMIN_DASHBOARD;
            case MANAGER -> NavigationPage.MANAGER_DASHBOARD;
            case INSTRUCTOR -> NavigationPage.INSTRUCTOR_DASHBOARD;
            case STUDENT -> NavigationPage.STUDENT_DASHBOARD;
            case FACILITIES_OFFICER -> NavigationPage.FACILITIES_OFFICER_DASHBOARD;
            case ATTENDANCE_OFFICER -> NavigationPage.ATTENDANCE_OFFICER_DASHBOARD;
        };
    };


    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    // Instantiate subclass matching the given Role, inside constructor has super() to call User superclass
    public static User create(String userId, String username, String email, String password, Role role, String createdAt) {
        if (role == null) {
            role = Role.STUDENT;
        }

        return switch (role) {
            case ADMIN -> new Admin(userId, username, email, password, createdAt);
            case MANAGER -> new Manager(userId, username, email, password, createdAt);
            case INSTRUCTOR -> new Instructor(userId, username, email, password, createdAt);
            case STUDENT -> new Student(userId, username, email, password, createdAt);
            case FACILITIES_OFFICER -> new FacilitiesOfficer(userId, username, email, password, createdAt);
            case ATTENDANCE_OFFICER -> new AttendanceOfficer(userId, username, email, password, createdAt);
        };
    }

    public String toCsvLine() {
        return String.format("%s,%s,%s,%s,%s,%s%n", userId, username, email, password, role.name(), createdAt);
    }

    
    // Parse every line from Users.txt and instantiates the respective User subclass
    public static User fromCsvLine(String line) {
        if (line == null || line.isBlank()) {
            return null;
        }
        String[] parts = line.split(",");
        if (parts.length < 6) {
            return null;
        }
        Role role;
        try {
            role = Role.valueOf(parts[4].trim().toUpperCase());
        } catch (IllegalArgumentException | NullPointerException e) {
            role = Role.STUDENT;
        }
        return create(
            parts[0].trim(),
            parts[1].trim(),
            parts[2].trim(),
            parts[3].trim(),
            role,
            parts[5].trim()
        );
    }
}
