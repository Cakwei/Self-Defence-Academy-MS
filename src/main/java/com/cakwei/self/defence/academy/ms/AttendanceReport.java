package com.cakwei.self.defence.academy.ms;

import com.cakwei.self.defence.academy.ms.managers.BookingManager;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Report class for summarizing and filtering student class attendance records.
 */
public class AttendanceReport extends Report {

    private final BookingManager bookingManager;
    private String classFilter;
    private String statusFilter;
    private String searchQuery;

    private List<ClassBooking> filteredBookings;
    private int presentCount;
    private int lateCount;
    private int absentCount;
    private int pendingCount;

    public AttendanceReport() {
        this(new BookingManager());
    }

    public AttendanceReport(BookingManager bookingManager) {
        super("Attendance Summary Report");
        this.bookingManager = (bookingManager != null) ? bookingManager : new BookingManager();
        this.filteredBookings = new ArrayList<>();
    }

    public void setFilters(String classFilter, String statusFilter, String searchQuery) {
        this.classFilter = classFilter;
        this.statusFilter = statusFilter;
        this.searchQuery = searchQuery;
    }

    public BookingManager getBookingManager() {
        return bookingManager;
    }

    public List<ClassBooking> getFilteredBookings() {
        return filteredBookings;
    }

    public int getPresentCount() {
        return presentCount;
    }

    public int getLateCount() {
        return lateCount;
    }

    public int getAbsentCount() {
        return absentCount;
    }

    public int getPendingCount() {
        return pendingCount;
    }

    public double getAttendanceRate() {
        int marked = presentCount + lateCount + absentCount;
        if (marked == 0) {
            return 0.0;
        }
        return ((double) (presentCount + lateCount) / marked) * 100.0;
    }

    @Override
    public void generate() {
        presentCount = 0;
        lateCount = 0;
        absentCount = 0;
        pendingCount = 0;

        try {
            filteredBookings = bookingManager.searchBookingsForAttendance(classFilter, statusFilter, searchQuery);
        } catch (IOException e) {
            System.err.println("Failed to load bookings for AttendanceReport: " + e.getMessage());
            filteredBookings = new ArrayList<>();
        }

        for (ClassBooking cb : filteredBookings) {
            String att = cb.getAttendanceStatus() != null ? cb.getAttendanceStatus().toUpperCase() : "PENDING";
            switch (att) {
                case "PRESENT" -> presentCount++;
                case "LATE" -> lateCount++;
                case "ABSENT" -> absentCount++;
                default -> pendingCount++;
            }
        }
    }

    @Override
    public String[] getColumnNames() {
        return new String[]{"Booking ID", "Student", "Class Name", "Instructor", "Date", "Time", "Attendance"};
    }

    @Override
    public Object[][] getTableData() {
        Object[][] data = new Object[filteredBookings.size()][7];
        for (int i = 0; i < filteredBookings.size(); i++) {
            ClassBooking cb = filteredBookings.get(i);
            data[i][0] = cb.getBookingId();
            data[i][1] = cb.getStudentUsername();
            data[i][2] = cb.getClassName();
            data[i][3] = cb.getInstructorName();
            data[i][4] = cb.getScheduleDate();
            data[i][5] = cb.getScheduleTime();
            data[i][6] = cb.getAttendanceStatus();
        }
        return data;
    }

    @Override
    public String getSummaryText() {
        return String.format(
            "Total: %d | Present: %d | Late: %d | Absent: %d | Pending: %d | Attendance Rate: %.1f%%",
            filteredBookings.size(), presentCount, lateCount, absentCount, pendingCount, getAttendanceRate()
        );
    }
}
