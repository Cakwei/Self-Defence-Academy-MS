import com.cakwei.self.defence.academy.ms.ClassBooking;
import com.cakwei.self.defence.academy.ms.ClassSchedule;
import com.cakwei.self.defence.academy.ms.managers.BookingManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class BookingManagerTest {

    @TempDir
    Path tempDir;

    private BookingManager bookingManager;

    @BeforeEach
    public void setUp() {
        Path tempDb = tempDir.resolve("BookingsTest.txt");
        bookingManager = new BookingManager(tempDb);
    }

    @Test
    public void testAutoSeedsInitialBookings() throws IOException {
        List<ClassBooking> all = bookingManager.getAllBookings();
        assertFalse(all.isEmpty());

        List<ClassBooking> alexBookings = bookingManager.getBookingsByStudent("AlexM");
        assertFalse(alexBookings.isEmpty());
    }

    @Test
    public void testBookClassSuccess() throws IOException {
        ClassSchedule cs = new ClassSchedule("CLS-2001", "Krav Maga Intensive", "Krav Maga", "DrAlan",
                "2026-11-28", "10:00 - 11:30", 175.0, 15, "AVAILABLE");

        ClassBooking booking = bookingManager.bookClass("SophiaV", cs);
        assertNotNull(booking);
        assertTrue(booking.getBookingId().startsWith("BKG-"));
        assertEquals("SophiaV", booking.getStudentUsername());
        assertEquals("CLS-2001", booking.getClassId());
        assertEquals("UNPAID", booking.getPaymentStatus());
        assertEquals("BOOKED", booking.getStatus());

        List<ClassBooking> list = bookingManager.getBookingsByStudent("SophiaV");
        assertEquals(1, list.size());
    }

    @Test
    public void testDuplicateBookingThrowsException() throws IOException {
        ClassSchedule cs = new ClassSchedule("CLS-2001", "Krav Maga Intensive", "Krav Maga", "DrAlan",
                "2026-11-28", "10:00 - 11:30", 175.0, 15, "AVAILABLE");

        bookingManager.bookClass("SophiaV", cs);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            bookingManager.bookClass("SophiaV", cs);
        });
        assertTrue(ex.getMessage().contains("already booked"));
    }

    @Test
    public void testRescheduleBooking() throws IOException {
        ClassSchedule cs1 = new ClassSchedule("CLS-2001", "Krav Maga 1", "Krav Maga", "DrAlan",
                "2026-11-28", "10:00 - 11:30", 175.0, 15, "AVAILABLE");
        ClassSchedule cs2 = new ClassSchedule("CLS-2002", "Krav Maga 2", "Krav Maga", "ProfJane",
                "2026-11-30", "14:00 - 15:30", 180.0, 15, "AVAILABLE");

        ClassBooking booking = bookingManager.bookClass("ElenaR", cs1);

        boolean rescheduled = bookingManager.rescheduleBooking(booking.getBookingId(), cs2);
        assertTrue(rescheduled);

        ClassBooking updated = bookingManager.getBookingById(booking.getBookingId());
        assertEquals("CLS-2002", updated.getClassId());
        assertEquals("Krav Maga 2", updated.getClassName());
        assertEquals("ProfJane", updated.getInstructorName());
        assertEquals("RESCHEDULED", updated.getStatus());
    }

    @Test
    public void testCancelBooking() throws IOException {
        ClassSchedule cs = new ClassSchedule("CLS-3001", "Boxing Sparring", "Boxing", "ProfJane",
                "2026-11-29", "12:00 - 13:00", 100.0, 10, "AVAILABLE");

        ClassBooking booking = bookingManager.bookClass("ChloeT", cs);
        assertEquals("BOOKED", booking.getStatus());

        boolean cancelled = bookingManager.cancelBooking(booking.getBookingId());
        assertTrue(cancelled);

        ClassBooking updated = bookingManager.getBookingById(booking.getBookingId());
        assertEquals("CANCELLED", updated.getStatus());

        // Rescheduling a cancelled booking should throw exception
        assertThrows(IllegalArgumentException.class, () -> {
            bookingManager.rescheduleBooking(booking.getBookingId(), cs);
        });
    }

    @Test
    public void testSearchBookings() throws IOException {
        List<ClassBooking> results = bookingManager.searchBookings("AlexM", "Judo");
        assertFalse(results.isEmpty());
        assertEquals("Judo Fundamentals", results.get(0).getClassName());

        List<ClassBooking> empty = bookingManager.searchBookings("AlexM", "NonExistentDiscipline");
        assertTrue(empty.isEmpty());
    }

    @Test
    public void testEnrolledCountAndCapacityLocking() throws IOException {
        // Create class with capacity 2
        ClassSchedule tightClass = new ClassSchedule("CLS-TIGHT", "Close Combat", "Tactical", "DrAlan",
                "2026-12-01", "09:00 - 10:00", 120.0, 2, "AVAILABLE");

        assertEquals(0, bookingManager.getEnrolledCount("CLS-TIGHT"));
        assertEquals(2, bookingManager.getRemainingSeats(tightClass));

        // First student books
        bookingManager.bookClass("StudentA", tightClass);
        assertEquals(1, bookingManager.getEnrolledCount("CLS-TIGHT"));
        assertEquals(1, bookingManager.getRemainingSeats(tightClass));

        // Second student books -> Class is now full
        bookingManager.bookClass("StudentB", tightClass);
        assertEquals(2, bookingManager.getEnrolledCount("CLS-TIGHT"));
        assertEquals(0, bookingManager.getRemainingSeats(tightClass));

        // Third student attempts to book -> throws IllegalStateException
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> {
            bookingManager.bookClass("StudentC", tightClass);
        });
        assertTrue(ex.getMessage().contains("fully booked"));

        // A student with a different class tries to reschedule into the full class -> throws IllegalStateException
        ClassSchedule otherClass = new ClassSchedule("CLS-OTHER", "Karate", "Karate", "Sensei",
                "2026-12-02", "11:00 - 12:00", 100.0, 10, "AVAILABLE");
        ClassBooking otherBooking = bookingManager.bookClass("StudentD", otherClass);

        IllegalStateException reschedEx = assertThrows(IllegalStateException.class, () -> {
            bookingManager.rescheduleBooking(otherBooking.getBookingId(), tightClass);
        });
        assertTrue(reschedEx.getMessage().contains("fully booked"));

        // When StudentA cancels their booking, seat opens up!
        ClassBooking bookingA = bookingManager.getBookingsByStudent("StudentA").get(0);
        bookingManager.cancelBooking(bookingA.getBookingId());

        assertEquals(1, bookingManager.getEnrolledCount("CLS-TIGHT"));
        assertEquals(1, bookingManager.getRemainingSeats(tightClass));

        // Now StudentC can successfully book
        ClassBooking bookingC = bookingManager.bookClass("StudentC", tightClass);
        assertNotNull(bookingC);
        assertEquals(2, bookingManager.getEnrolledCount("CLS-TIGHT"));
    }

    @Test
    public void testRescheduleBlocksDuplicateAndMarkedAttendance() throws IOException {
        ClassSchedule class1 = new ClassSchedule("CLS-R1", "Judo", "Judo", "ProfJane",
                "2026-12-10", "10:00 - 11:00", 100.0, 10, "AVAILABLE");
        ClassSchedule class2 = new ClassSchedule("CLS-R2", "Boxing", "Boxing", "DrAlan",
                "2026-12-11", "10:00 - 11:00", 100.0, 10, "AVAILABLE");

        ClassBooking b1 = bookingManager.bookClass("ReschedUser", class1);
        bookingManager.bookClass("ReschedUser", class2);

        // Cannot reschedule b1 into class2 because ReschedUser already has an active booking for class2
        assertThrows(IllegalStateException.class, () -> {
            bookingManager.rescheduleBooking(b1.getBookingId(), class2);
        });

        // Mark attendance PRESENT on paid b1 -> cannot reschedule anymore
        bookingManager.updatePaymentStatus(b1.getBookingId(), "PAID");
        bookingManager.updateAttendanceStatus(b1.getBookingId(), "PRESENT");
        ClassSchedule class3 = new ClassSchedule("CLS-R3", "Karate", "Karate", "DrAlan",
                "2026-12-12", "10:00 - 11:00", 100.0, 10, "AVAILABLE");
        assertThrows(IllegalStateException.class, () -> {
            bookingManager.rescheduleBooking(b1.getBookingId(), class3);
        });
    }

    @Test
    public void testReschedulePaidBookingPriceAdjustments() throws IOException {
        ClassSchedule baseClass = new ClassSchedule("CLS-P1", "Judo Basic", "Judo", "ProfJane",
                "2026-12-15", "10:00 - 11:00", 120.0, 10, "AVAILABLE");
        ClassSchedule higherClass = new ClassSchedule("CLS-P2", "MMA Pro", "MMA", "DrAlan",
                "2026-12-16", "14:00 - 15:30", 180.0, 10, "AVAILABLE");
        ClassSchedule cheaperClass = new ClassSchedule("CLS-P3", "Boxing Intro", "Boxing", "ProfJane",
                "2026-12-17", "16:00 - 17:00", 90.0, 10, "AVAILABLE");

        // 1. PAID booking rescheduled to higher-priced class -> UNPAID with remaining balance
        ClassBooking upgradeBooking = bookingManager.bookClass("PaidUser1", baseClass);
        bookingManager.updatePaymentStatus(upgradeBooking.getBookingId(), "PAID");

        assertTrue(bookingManager.rescheduleBooking(upgradeBooking.getBookingId(), higherClass));
        ClassBooking upgraded = bookingManager.getBookingById(upgradeBooking.getBookingId());
        assertEquals("RESCHEDULED", upgraded.getStatus());
        assertEquals("UNPAID", upgraded.getPaymentStatus());
        assertEquals(60.0, upgraded.getFee(), 0.001);

        // 2. PAID booking rescheduled to cheaper class -> stays PAID with new class fee
        ClassBooking downgradeBooking = bookingManager.bookClass("PaidUser2", baseClass);
        bookingManager.updatePaymentStatus(downgradeBooking.getBookingId(), "PAID");

        assertTrue(bookingManager.rescheduleBooking(downgradeBooking.getBookingId(), cheaperClass));
        ClassBooking downgraded = bookingManager.getBookingById(downgradeBooking.getBookingId());
        assertEquals("RESCHEDULED", downgraded.getStatus());
        assertEquals("PAID", downgraded.getPaymentStatus());
        assertEquals(90.0, downgraded.getFee(), 0.001);
    }

    @Test
    public void testAutoCancelExpiredUnpaidBookings() throws IOException {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String expiredTime = LocalDateTime.now().minusHours(25).format(fmt);
        String freshTime = LocalDateTime.now().minusHours(1).format(fmt);
        String futureDate = LocalDate.now().plusDays(5).toString();

        ClassBooking expiredUnpaid = new ClassBooking("BKG-EXP1", "UserA", "CLS-E1", "Judo", "ProfJane",
                futureDate, "10:00 - 11:30", 120.0, "BOOKED", "UNPAID", "PENDING", expiredTime);
        ClassBooking freshUnpaid = new ClassBooking("BKG-EXP2", "UserB", "CLS-E1", "Judo", "ProfJane",
                futureDate, "10:00 - 11:30", 120.0, "BOOKED", "UNPAID", "PENDING", freshTime);
        ClassBooking oldPaid = new ClassBooking("BKG-EXP3", "UserC", "CLS-E1", "Judo", "ProfJane",
                futureDate, "10:00 - 11:30", 120.0, "BOOKED", "PAID", "PENDING", expiredTime);

        bookingManager.saveAllBookings(List.of(expiredUnpaid, freshUnpaid, oldPaid));

        int cancelled = bookingManager.autoCancelExpiredUnpaidBookings();
        assertEquals(1, cancelled);
        assertEquals("CANCELLED", bookingManager.getBookingById("BKG-EXP1").getStatus());
        assertEquals("BOOKED", bookingManager.getBookingById("BKG-EXP2").getStatus());
        assertEquals("BOOKED", bookingManager.getBookingById("BKG-EXP3").getStatus());
    }

    @Test
    public void testAutoClosePastPendingAttendanceAndPaidGate() throws IOException {
        String pastDate = LocalDate.now().minusDays(2).toString();
        String futureDate = LocalDate.now().plusDays(3).toString();

        ClassBooking pastPending = new ClassBooking("BKG-ATT1", "UserA", "CLS-A1", "Karate", "DrAlan",
                pastDate, "10:00 - 11:30", 120.0, "BOOKED", "PAID", "PENDING", "2026-11-01 09:00:00");
        ClassBooking futurePending = new ClassBooking("BKG-ATT2", "UserB", "CLS-A2", "Karate", "DrAlan",
                futureDate, "10:00 - 11:30", 120.0, "BOOKED", "UNPAID", "PENDING", "2026-11-20 09:00:00");

        bookingManager.saveAllBookings(List.of(pastPending, futurePending));

        int closed = bookingManager.autoClosePastPendingAttendance();
        assertEquals(1, closed);
        assertEquals("ABSENT", bookingManager.getBookingById("BKG-ATT1").getAttendanceStatus());
        assertEquals("PENDING", bookingManager.getBookingById("BKG-ATT2").getAttendanceStatus());

        assertThrows(IllegalStateException.class, () -> {
            bookingManager.updateAttendanceStatus("BKG-ATT2", "PRESENT");
        });
    }

    @Test
    public void testPastClassAndCutoffRestrictions() throws IOException {
        ClassSchedule pastClass = new ClassSchedule("CLS-PAST", "Old Judo", "Judo", "ProfJane",
                LocalDate.now().minusDays(1).toString(), "10:00 - 11:30", 120.0, 10, "AVAILABLE");
        assertThrows(IllegalStateException.class, () -> bookingManager.bookClass("UserA", pastClass));

        ClassSchedule imminentClass = new ClassSchedule("CLS-SOON", "Imminent Boxing", "Boxing", "ProfJane",
                LocalDate.now().toString(), "23:59 - 23:59", 100.0, 10, "AVAILABLE");
        ClassBooking soonBooking = bookingManager.bookClass("UserA", imminentClass);

        ClassSchedule futureClass = new ClassSchedule("CLS-FUT", "Future Boxing", "Boxing", "ProfJane",
                LocalDate.now().plusDays(5).toString(), "10:00 - 11:30", 100.0, 10, "AVAILABLE");

        assertThrows(IllegalStateException.class, () ->
                bookingManager.rescheduleBooking(soonBooking.getBookingId(), futureClass));
        assertThrows(IllegalStateException.class, () ->
                bookingManager.cancelBooking(soonBooking.getBookingId()));
    }
}

