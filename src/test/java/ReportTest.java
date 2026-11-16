import com.cakwei.self.defence.academy.ms.RevenueReport;
import com.cakwei.self.defence.academy.ms.Role;
import com.cakwei.self.defence.academy.ms.StaffReport;
import com.cakwei.self.defence.academy.ms.User;
import com.cakwei.self.defence.academy.ms.managers.UserManager;
import com.cakwei.self.defence.academy.ms.ui.AddAdmin;
import com.cakwei.self.defence.academy.ms.ui.EditRevenueReport;
import com.cakwei.self.defence.academy.ms.ui.RevenueReportPanel;
import com.cakwei.self.defence.academy.ms.ui.StaffReportPanel;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class ReportTest {

    @TempDir
    Path tempDir;

    private UserManager userManager;
    private Path userDbPath;
    private Path revenueDbPath;

    @BeforeEach
    public void setUp() throws IOException {
        userDbPath = tempDir.resolve("TestUsers.txt");
        revenueDbPath = tempDir.resolve("TestRevenue.txt");

        userManager = new UserManager(userDbPath);

        // Populate mock users across staff and student roles
        userManager.registerUser("admin_one", "admin1@test.com", "Admin@1234", Role.ADMIN);
        userManager.registerUser("admin_two", "admin2@test.com", "Admin@5678", Role.ADMIN);
        userManager.registerUser("coach_mike", "mike@test.com", "Coach@1234", Role.INSTRUCTOR);
        userManager.registerUser("coach_sarah", "sarah@test.com", "Coach@5678", Role.INSTRUCTOR);
        userManager.registerUser("officer_bob", "bob@test.com", "Officer@123", Role.FACILITIES_OFFICER);
        userManager.registerUser("student_leo", "leo@test.com", "Student@123", Role.STUDENT); // Should be excluded from staff

        // Populate mock revenue transactions
        RevenueReport initReport = new RevenueReport(2026, null, revenueDbPath);
        initReport.saveRecord(new RevenueReport("REG-01", "Leo", "Judo", 100.0, "2026-10-01"));
        initReport.saveRecord(new RevenueReport("REG-02", "Alex", "Karate", 150.0, "2026-10-15"));
        initReport.saveRecord(new RevenueReport("REG-03", "Elena", "Boxing", 120.0, "2026-09-20"));
        initReport.saveRecord(new RevenueReport("REG-04", "Marcus", "Krav Maga", 200.0, "2025-10-10")); // Different year
    }

    @Test
    public void testStaffReportAllStaffAndHeadcounts() {
        StaffReport report = new StaffReport(userManager);
        report.setFilters(null, null);
        report.generate();

        // 2 Admins, 2 Instructors, 1 Facilities Officer = 5 total staff
        assertEquals(5, report.getFilteredStaff().size());

        Map<Role, Integer> headcounts = report.getHeadcountByRole();
        assertEquals(2, headcounts.get(Role.ADMIN));
        assertEquals(2, headcounts.get(Role.INSTRUCTOR));
        assertEquals(1, headcounts.get(Role.FACILITIES_OFFICER));

        // Table headers and rows
        assertEquals(5, report.getColumnNames().length);
        assertEquals(5, report.getTableData().length);
    }

    @Test
    public void testStaffReportFilterByRole() {
        StaffReport report = new StaffReport(userManager);
        report.setFilters(Role.INSTRUCTOR, null);
        report.generate();

        assertEquals(2, report.getFilteredStaff().size());
        for (User u : report.getFilteredStaff()) {
            assertEquals(Role.INSTRUCTOR, u.getRole());
        }
    }

    @Test
    public void testStaffReportFilterByName() {
        StaffReport report = new StaffReport(userManager);
        report.setFilters(null, "sarah");
        report.generate();

        assertEquals(1, report.getFilteredStaff().size());
        assertEquals("coach_sarah", report.getFilteredStaff().get(0).getUsername());
    }

    @Test
    public void testStaffReportCrud() throws IOException {
        StaffReport report = new StaffReport(userManager);
        assertEquals(5, report.loadAllStaff().size());

        // CREATE
        User newStaff = report.addStaff("officer_carol", "carol@test.com", "Officer@1234", Role.FACILITIES_OFFICER);
        assertNotNull(newStaff);
        assertEquals(6, report.loadAllStaff().size());

        // READ & GENERATE
        report.generate();
        assertEquals(6, report.getFilteredStaff().size());
        assertEquals(2, report.getHeadcountByRole().get(Role.FACILITIES_OFFICER));

        // UPDATE
        User updated = report.updateStaff(newStaff.getUserId(), "officer_carol_v2", "carol_v2@test.com", Role.INSTRUCTOR);
        assertNotNull(updated);
        assertEquals("officer_carol_v2", updated.getUsername());
        assertEquals(Role.INSTRUCTOR, updated.getRole());

        // Verify persisted
        report.generate();
        assertEquals(3, report.getHeadcountByRole().get(Role.INSTRUCTOR));
        assertEquals(1, report.getHeadcountByRole().get(Role.FACILITIES_OFFICER));

        // ELETE
        boolean deleted = report.deleteStaff(newStaff.getUserId());
        assertTrue(deleted);
        assertEquals(5, report.loadAllStaff().size());

        boolean notFound = report.deleteStaff("NON_EXISTENT");
        assertFalse(notFound);
    }

    @Test
    public void testRevenueReportAnnual() {
        RevenueReport report = new RevenueReport(2026, null, revenueDbPath);
        report.generate();

        // 3 records in 2026 ($100 + $150 + $120 = $370.0)
        assertEquals(3, report.getTotalRegistrations());
        assertEquals(370.0, report.getTotalRevenue(), 0.01);
        assertEquals(3, report.getTableData().length);
        assertTrue(report.getSummaryText().contains("370.00"));
    }

    @Test
    public void testRevenueReportMonthly() {
        RevenueReport report = new RevenueReport(2026, 10, revenueDbPath); // October 2026
        report.generate();

        // 2 records in October 2026 ($100 + $150 = $250.0)
        assertEquals(2, report.getTotalRegistrations());
        assertEquals(250.0, report.getTotalRevenue(), 0.01);
        assertEquals(2, report.getTableData().length);
        assertTrue(report.getSummaryText().contains("250.00"));
    }

    @Test
    public void testDeleteRecord() throws IOException {
        RevenueReport report = new RevenueReport(revenueDbPath);
        assertEquals(4, report.loadAllRecords().size());

        boolean deleted = report.deleteRecord("REG-02");
        assertTrue(deleted);
        assertEquals(3, report.loadAllRecords().size());

        boolean notFound = report.deleteRecord("NON_EXISTENT");
        assertFalse(notFound);
    }

    @Test
    public void testUpdateRecord() throws IOException {
        RevenueReport report = new RevenueReport(revenueDbPath);
        RevenueReport updated = new RevenueReport("REG-01", "Leo Updated", "Judo Advanced", 180.0, "2026-10-02");
        boolean success = report.updateRecord(updated);
        assertTrue(success);

        RevenueReport found = report.loadAllRecords().stream()
                .filter(r -> "REG-01".equals(r.getRegistrationId()))
                .findFirst().orElse(null);
        assertNotNull(found);
        assertEquals("Leo Updated", found.getStudentName());
        assertEquals("Judo Advanced", found.getClassName());
        assertEquals(180.0, found.getFee(), 0.001);
        assertEquals("2026-10-02", found.getDate());
    }

    @Test
    public void testRevenueReportPanelInitialization() {
        System.setProperty("java.awt.headless", "true");
        RevenueReportPanel panel = new RevenueReportPanel();
        assertNotNull(panel);
        assertTrue(panel.getTable().getRowCount() > 0, "Revenue table should load records from DB");
        assertEquals(5, panel.getTable().getColumnCount(), "Revenue report should only have view columns (no Action column)");
        assertFalse(panel.getTable().isCellEditable(0, 0));
        assertNotNull(panel.getYearFilterComboBox());
        assertNotNull(panel.getMonthFilterComboBox());
        assertNotNull(panel.getSummaryLabel());
        assertTrue(panel.getSummaryLabel().getText().contains("Total Revenue:"));

        // Test filtering by year (annual report)
        panel.getYearFilterComboBox().setSelectedItem("2026");
        panel.getMonthFilterComboBox().setSelectedItem("All Months");
        int count2026 = panel.getTable().getRowCount();
        assertTrue(count2026 > 0);
        for (int i = 0; i < count2026; i++) {
            assertTrue(panel.getTable().getValueAt(i, 4).toString().startsWith("2026-"));
        }

        // Test filtering by month (monthly report)
        panel.getMonthFilterComboBox().setSelectedItem("10 - October");
        int countOct2026 = panel.getTable().getRowCount();
        assertTrue(countOct2026 > 0);
        assertTrue(countOct2026 <= count2026);
        for (int i = 0; i < countOct2026; i++) {
            assertTrue(panel.getTable().getValueAt(i, 4).toString().startsWith("2026-10-"));
        }

        // Test search query
        panel.getYearFilterComboBox().setSelectedItem("All Years");
        panel.getMonthFilterComboBox().setSelectedItem("All Months");
        panel.getSearchField().setText("Judo");
        assertTrue(panel.getTable().getRowCount() > 0);
        for (int i = 0; i < panel.getTable().getRowCount(); i++) {
            assertTrue(panel.getTable().getValueAt(i, 2).toString().contains("Judo"));
        }
    }

    @Test
    public void testStaffReportPanelInitialization() {
        System.setProperty("java.awt.headless", "true");
        StaffReportPanel panel = new StaffReportPanel();
        assertNotNull(panel);
        assertTrue(panel.getTable().getRowCount() > 0, "Staff table should not be empty on load");
        assertEquals(5, panel.getTable().getColumnCount(), "Staff report should only have view columns (no Action column)");
        assertFalse(panel.getTable().isCellEditable(0, 0));
        assertEquals("All Roles", panel.getRoleFilterComboBox().getSelectedItem());

        // Test filtering by role
        panel.getRoleFilterComboBox().setSelectedItem("ADMIN");
        int adminCount = panel.getTable().getRowCount();
        for (int i = 0; i < adminCount; i++) {
            assertEquals("ADMIN", panel.getTable().getValueAt(i, 3));
        }

        // Test search filter
        panel.getRoleFilterComboBox().setSelectedItem("All Roles");
        panel.getSearchField().setText("Jane");
        assertTrue(panel.getTable().getRowCount() > 0);
        for (int i = 0; i < panel.getTable().getRowCount(); i++) {
            assertTrue(panel.getTable().getValueAt(i, 1).toString().contains("Jane"));
        }

        // Verify headcount label was updated
        assertTrue(panel.getHeadcountLabel().getText().contains("Administrators:"));
    }

    @Test
    public void testEditRevenueReportInitialization() {
        if (GraphicsEnvironment.isHeadless()) {
            return;
        }
        EditRevenueReport dialog =
                new EditRevenueReport(null, true, "REG-01", "Leo", "Judo", "120.00", "2026-10-01");
        assertNotNull(dialog);
        assertEquals("Leo", dialog.studentInput.getText());
        assertEquals("Judo", dialog.classInput.getText());
        assertEquals("120.00", dialog.feeInput.getText());
        assertEquals("2026-10-01", dialog.dateInput.getText());
        assertEquals("REG-01", dialog.getRegistrationId());
    }

    @Test
    public void testAddAdminInitialization() {
        if (GraphicsEnvironment.isHeadless()) {
            return;
        }
        AddAdmin dialog =
                new AddAdmin(null, true);
        assertNotNull(dialog);
    }
}

