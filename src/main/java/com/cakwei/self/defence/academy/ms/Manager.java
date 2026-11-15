package com.cakwei.self.defence.academy.ms;

import com.cakwei.self.defence.academy.ms.managers.UserManager;
import java.io.IOException;
import java.time.LocalDate;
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
