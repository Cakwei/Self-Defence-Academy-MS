package com.cakwei.self.defence.academy.ms;

import com.cakwei.self.defence.academy.ms.managers.UserManager;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class StaffReport extends Report {

    private Role roleFilter;
    private String nameFilter;

    private final UserManager userManager;
    private List<User> filteredStaff;
    private final Map<Role, Integer> headcountByRole;
    
    public static final Path DEFAULT_DB_PATH = Path.of("src/main/java/com/cakwei/self/defence/academy/ms/db/Users.txt");

    public StaffReport() {
        this(new UserManager(DEFAULT_DB_PATH), DEFAULT_DB_PATH);
    }

    public StaffReport(UserManager userManager) {
        this(userManager, (userManager != null && userManager.getDbPath() != null) ? userManager.getDbPath() : DEFAULT_DB_PATH);
    }

    public StaffReport(UserManager userManager, Path dbPath) {
        super("Staff Members Report");
        this.userManager = (userManager != null) ? userManager : new UserManager(dbPath);
        this.filteredStaff = new ArrayList<>();
        this.headcountByRole = new EnumMap<>(Role.class);
        resetHeadcountMap();
    }
        

    private void resetHeadcountMap() {
        headcountByRole.put(Role.ADMIN, 0);
        headcountByRole.put(Role.INSTRUCTOR, 0);
        headcountByRole.put(Role.FACILITIES_OFFICER, 0);
    }

    //  Applies filters for generate() call
     public void setFilters(Role roleFilter, String nameFilter) {
        this.roleFilter = roleFilter;
        this.nameFilter = (nameFilter != null) ? nameFilter.trim().toLowerCase() : null;
    }

    @Override
    public void generate() {
        resetHeadcountMap();
        filteredStaff = new ArrayList<>();

        List<User> allUsers;
        try {
            allUsers = userManager.getAllUsers();
        } catch (IOException e) {
            System.err.println("Failed to load users for StaffReport: " + e.getMessage());
            allUsers = new ArrayList<>();
        }

        for (User user : allUsers) {
            Role userRole = user.getRole();
            // Go next if not STAFF
            if (!isStaffRole(userRole)) {
                continue;
            }

            // Tally overall staff headcount by role
            headcountByRole.put(userRole, headcountByRole.getOrDefault(userRole, 0) + 1);

            // Applies role filter
            if (roleFilter != null && userRole != roleFilter) {
                continue;
            }

            // Applies name filter
            if (nameFilter != null && !nameFilter.isEmpty()) {
                String username = user.getUsername() != null ? user.getUsername().toLowerCase() : "";
                if (!username.contains(nameFilter)) {
                    continue;
                }
            }

            filteredStaff.add(user);
        }
    }

    @Override
    public String[] getColumnNames() {
        return new String[]{"User ID", "Username", "Email", "Role", "Created At"};
    }

    @Override
    public Object[][] getTableData() {
        Object[][] data = new Object[filteredStaff.size()][5];
        for (int i = 0; i < filteredStaff.size(); i++) {
            User user = filteredStaff.get(i);
            data[i][0] = user.getUserId();
            data[i][1] = user.getUsername();
            data[i][2] = user.getEmail();
            data[i][3] = user.getRole() != null ? user.getRole().name() : "";
            data[i][4] = user.getCreatedAt();
        }
        return data;
    }

    @Override
    public String getSummaryText() {
        int adminCount = headcountByRole.getOrDefault(Role.ADMIN, 0);
        int instructorCount = headcountByRole.getOrDefault(Role.INSTRUCTOR, 0);
        int officerCount = headcountByRole.getOrDefault(Role.FACILITIES_OFFICER, 0);
        int totalStaff = adminCount + instructorCount + officerCount;

        return String.format("Headcount — Administrators: %d | Instructors: %d | Facilities Officers: %d | Total Staff: %d (Showing: %d)",
                adminCount, instructorCount, officerCount, totalStaff, filteredStaff.size());
    }

    public List<User> getFilteredStaff() {
        return filteredStaff;
    }

    public Map<Role, Integer> getHeadcountByRole() {
        return headcountByRole;
    }

    public Role getRoleFilter() {
        return roleFilter;
    }

    public String getNameFilter() {
        return nameFilter;
    }
    
    
    public UserManager getUserManager() {
        return userManager;
    }

    public boolean isStaffRole(Role role) {
        return role == Role.ADMIN || role == Role.INSTRUCTOR || role == Role.FACILITIES_OFFICER;
    }

    // Register new staff member
    public User addStaff(String username, String email, String password, Role role) throws IOException, IllegalArgumentException {
        if (!isStaffRole(role)) {
            throw new IllegalArgumentException("Role " + role + " is not a valid staff role (must be ADMIN, INSTRUCTOR, or FACILITIES_OFFICER).");
        }
        return userManager.registerUser(username, email, password, role);
    }

    // Load all staff members from Users.txt
    public List<User> loadAllStaff() {
        List<User> staff = new ArrayList<>();
        try {
            List<User> allUsers = userManager.getAllUsers();
            for (User u : allUsers) {
                if (isStaffRole(u.getRole())) {
                    staff.add(u);
                }
            }
        } catch (IOException e) {
            System.err.println("Failed to read staff database file: " + e.getMessage());
        }
        return staff;
    }

    // Update staff details
    public User updateStaff(String userId, String username, String email, Role role) throws IOException {
        if (role != null && !isStaffRole(role)) {
            throw new IllegalArgumentException("Role " + role + " is not a valid staff role.");
        }
        return userManager.updateUser(userId, username, email, role);
    }

    // Remove staff member by user ID
    public boolean deleteStaff(String userId) throws IOException {
        return userManager.deleteUser(userId);
    }
}

