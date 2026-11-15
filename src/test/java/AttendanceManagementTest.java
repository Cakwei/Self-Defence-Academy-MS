import com.cakwei.self.defence.academy.ms.AttendanceReport;
import com.cakwei.self.defence.academy.ms.ClassBooking;
import com.cakwei.self.defence.academy.ms.managers.BookingManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class AttendanceManagementTest {

    @TempDir
    Path tempDir;

    private BookingManager bookingManager;
    private AttendanceReport attendanceReport;

    @BeforeEach
    void setUp() throws IOException {
        Path bookingsDb = tempDir.resolve("Bookings.txt");
        bookingManager = new BookingManager(bookingsDb);

        List<ClassBooking> seeds = List.of(
            new ClassBooking("BKG-3001", "AlexM", "CLS-1001", "Judo Fundamentals", "ProfJane", "2026-11-10", "10:00 - 11:30", 120.0, "BOOKED", "PAID", "PRESENT", "2026-11-01 09:00:00"),
            new ClassBooking("BKG-3002", "SophiaV", "CLS-1001", "Judo Fundamentals", "ProfJane", "2026-11-10", "10:00 - 11:30", 120.0, "BOOKED", "PAID", "LATE", "2026-11-01 09:30:00"),
            new ClassBooking("BKG-3003", "LiamK", "CLS-1002", "Karate Sparring", "DrAlan", "2026-11-11", "14:00 - 15:30", 150.0, "BOOKED", "UNPAID", "ABSENT", "2026-11-02 10:00:00"),
            new ClassBooking("BKG-3004", "EthanW", "CLS-1002", "Karate Sparring", "DrAlan", "2026-11-11", "14:00 - 15:30", 150.0, "BOOKED", "PAID", "PENDING", "2026-11-02 11:00:00"),
            new ClassBooking("BKG-3005", "ChloeT", "CLS-1002", "Karate Sparring", "DrAlan", "2026-11-11", "14:00 - 15:30", 150.0, "CANCELLED", "UNPAID", "PENDING", "2026-11-02 12:00:00")
        );
        bookingManager.saveAllBookings(seeds);
        attendanceReport = new AttendanceReport(bookingManager);
    }

    @Test
    void testUpdateAttendanceStatusSuccess() throws IOException {
        boolean updated = bookingManager.updateAttendanceStatus("BKG-3004", "present");
        assertTrue(updated);

        List<ClassBooking> results = bookingManager.searchBookingsForAttendance("All Classes", "All Statuses", "BKG-3004");
        assertEquals(1, results.size());
        assertEquals("PRESENT", results.get(0).getAttendanceStatus());
    }

    @Test
    void testUpdateAttendanceStatusInvalidThrows() {
        assertThrows(IllegalArgumentException.class, () ->
            bookingManager.updateAttendanceStatus("BKG-3004", "EXCUSED")
        );
        assertThrows(IllegalArgumentException.class, () ->
            bookingManager.updateAttendanceStatus("", "PRESENT")
        );
    }

    @Test
    void testUpdateAttendanceOnCancelledBookingThrows() {
        assertThrows(IllegalArgumentException.class, () ->
            bookingManager.updateAttendanceStatus("BKG-3005", "PRESENT")
        );
    }

    @Test
    void testSearchBookingsForAttendanceExcludesCancelledAndFilters() throws IOException {
        List<ClassBooking> allActive = bookingManager.searchBookingsForAttendance("All Classes", "All Statuses", "");
        assertEquals(4, allActive.size());

        List<ClassBooking> judoOnly = bookingManager.searchBookingsForAttendance("Judo Fundamentals", "All Statuses", "");
        assertEquals(2, judoOnly.size());

        List<ClassBooking> karateAbsent = bookingManager.searchBookingsForAttendance("Karate Sparring", "ABSENT", "");
        assertEquals(1, karateAbsent.size());
        assertEquals("LiamK", karateAbsent.get(0).getStudentUsername());

        List<ClassBooking> searchSophia = bookingManager.searchBookingsForAttendance("All Classes", "All Statuses", "sophia");
        assertEquals(1, searchSophia.size());
        assertEquals("BKG-3002", searchSophia.get(0).getBookingId());
    }

    @Test
    void testAttendanceReportGenerateAndMetrics() {
        attendanceReport.setFilters("All Classes", "All Statuses", "");
        attendanceReport.generate();

        assertEquals(4, attendanceReport.getFilteredBookings().size());
        assertEquals(1, attendanceReport.getPresentCount());
        assertEquals(1, attendanceReport.getLateCount());
        assertEquals(1, attendanceReport.getAbsentCount());
        assertEquals(1, attendanceReport.getPendingCount());
        // Marked = 3 (1 PRESENT + 1 LATE + 1 ABSENT); Present+Late = 2 -> 66.666...%
        assertEquals(66.666, attendanceReport.getAttendanceRate(), 0.01);
        assertEquals(4, attendanceReport.getTableData().length);
        assertTrue(attendanceReport.getSummaryText().contains("Total: 4"));
    }
}
