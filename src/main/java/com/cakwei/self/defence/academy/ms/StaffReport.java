package com.cakwei.self.defence.academy.ms;

import com.cakwei.self.defence.academy.ms.Role;
import com.cakwei.self.defence.academy.ms.User;
import com.cakwei.self.defence.academy.ms.managers.UserManager;

import java.io.IOException;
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

    public StaffReport() {
        this(new UserManager());
    }

    public StaffReport(UserManager userManager) {
        super("Staff Members Report");
        this.userManager = userManager;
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

    private boolean isStaffRole(Role role) {
        return role == Role.ADMIN || role == Role.INSTRUCTOR || role == Role.FACILITIES_OFFICER;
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
}

