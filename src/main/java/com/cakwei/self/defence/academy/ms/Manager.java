package com.cakwei.self.defence.academy.ms;

import com.cakwei.self.defence.academy.ms.service.UserManager;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Manager extends User {

    private final UserManager userManager = new UserManager();

    public Manager() {
        super();
    }
    
    public Manager(String userId, String username, String email, String password, String createdAt) {
        super(userId, username, email, password, Role.MANAGER, createdAt);
    }

    @Override
    public NavigationPage getDashboardRoute() {
        return NavigationPage.MANAGER_DASHBOARD;
    }
   
    // Adds a new administrator to the system
    public Admin addAdministrator(String username, String email, String password) throws IOException, IllegalArgumentException {
        User user = userManager.registerUser(username, email, password, Role.ADMIN);
        return (Admin) user;
    }

    public List<Admin> viewAdministrators() {
        // TODO: Read from Users.txt and filter for users with Role.ADMIN
        return new ArrayList<>();
    }

    // Searches administrators by matching username or email
    public List<Admin> searchAdministrators(String query) {
        // TODO: Filter viewAdministrators() by username or email containing query
        return new ArrayList<>();
    }

    // Updates an existing administrator's details
    public boolean updateAdministrator(String adminId, String newUsername, String newEmail) {
        // TODO: Locate administrator by adminId in Users.txt and update fields
        return false;
    }

    // Deletes an administrator by user ID
    public boolean deleteAdministrator(String adminId) {
        // TODO: Remove administrator record with matching adminId from Users.txt
        return false;
    }

    // Retrieves the complete staff report covering:
    // Administrator, Instructor, and Facilities Officer.
    public List<User> viewStaffReport() {
        // TODO: Retrieve all users where role is ADMIN, INSTRUCTOR, or FACILITIES_OFFICER
        return new ArrayList<>();
    }

    // Filters the staff report by role and/or staff name.
    public List<User> searchStaffReport(Role roleFilter, String nameFilter) {
        // TODO: Filter viewStaffReport() matching roleFilter (if non-null) and nameFilter
        return new ArrayList<>();
    }

    // Aggregates the total headcount of staff for each staff role.
    public Map<Role, Integer> getStaffCountByRole() {
        // TODO: Count occurrences of ADMIN, INSTRUCTOR, and FACILITIES_OFFICER in staff list
        return new HashMap<>();
    }

    // Retrieves all recorded revenue records.
    public List<RevenueRecord> viewRevenueReport() {
        // TODO: Load all revenue / registration transaction records
        return new ArrayList<>();
    }

    // Filters revenue records by a specific calendar year.
    public List<RevenueRecord> filterRevenueReportByYear(int year) {
        // TODO: Filter viewRevenueReport() where record date year matches the given year
        return new ArrayList<>();
    }

    // Filters revenue records by a specific month and year.
     
    public List<RevenueRecord> filterRevenueReportByMonth(int year, int month) {
        // TODO: Filter viewRevenueReport() matching given year and month
        return new ArrayList<>();
    }

    // Calculates the total number of class registrations from a list of revenue records.
    public int calculateTotalRegistrations(List<RevenueRecord> records) {
        if (records == null) {
            return 0;
        }
        return records.size();
    }

    // Calculates the total revenue generated from a list of revenue records.
    public double calculateTotalRevenue(List<RevenueRecord> records) {
        if (records == null) {
            return 0.0;
        }
        // TODO: Sum the fee of each record in the list
        return 0.0;
    }
}
