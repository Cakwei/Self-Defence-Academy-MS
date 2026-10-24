package com.cakwei.self.defence.academy.ms;

import com.cakwei.self.defence.academy.ms.managers.UserManager;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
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

    // STAFF REPORT (Delegates to StaffReport)
    public StaffReport generateStaffReport(Role roleFilter, String nameFilter) {
        StaffReport report = new StaffReport(userManager);
        report.setFilters(roleFilter, nameFilter);
        report.generate();
        return report;
    }
    
    public List<User> viewStaffReport() {
        return generateStaffReport(null, null).getFilteredStaff();
    }

    public List<User> searchStaffReport(Role roleFilter, String nameFilter) {
        return generateStaffReport(roleFilter, nameFilter).getFilteredStaff();
    }

    public Map<Role, Integer> getStaffCountByRole() {
        return generateStaffReport(null, null).getHeadcountByRole();
    }

    // REVENUE REPORT (Delegates to RevenueReport)
    public RevenueReport generateRevenueReport(int year, Integer month) {
        RevenueReport report = new RevenueReport(year, month);
        report.generate();
        return report;
    }

    public List<RevenueReport> viewRevenueReport() {
        return new RevenueReport(LocalDate.now().getYear()).loadAllRecords();
    }

    public List<RevenueReport> filterRevenueReportByYear(int year) {
        return generateRevenueReport(year, null).getFilteredRecords();
    }

    public List<RevenueReport> filterRevenueReportByMonth(int year, int month) {
        return generateRevenueReport(year, month).getFilteredRecords();
    }

    public int calculateTotalRegistrations(List<RevenueReport> records) {
        return records != null ? records.size() : 0;
    }

    public double calculateTotalRevenue(List<RevenueReport> records) {
        if (records == null) {
            return 0.0;
        }
        return records.stream().mapToDouble(RevenueReport::getFee).sum();
    }

}
