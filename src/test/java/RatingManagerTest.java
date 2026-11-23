import com.cakwei.self.defence.academy.ms.ClassSchedule;
import com.cakwei.self.defence.academy.ms.InstructorRating;
import com.cakwei.self.defence.academy.ms.managers.BookingManager;
import com.cakwei.self.defence.academy.ms.managers.RatingManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class RatingManagerTest {

    @TempDir
    Path tempDir;

    private RatingManager ratingManager;

    @BeforeEach
    public void setUp() {
        Path tempDb = tempDir.resolve("RatingsTest.txt");
        ratingManager = new RatingManager(tempDb);
    }

    @Test
    public void testAutoSeedsInitialRatings() throws IOException {
        List<InstructorRating> ratings = ratingManager.getAllRatings();
        assertFalse(ratings.isEmpty());
        assertTrue(ratings.size() >= 2);
    }

    @Test
    public void testAddRatingSuccess() throws IOException {
        InstructorRating rating = ratingManager.addRating("EthanW", "ProfJane", "Boxing Basics", 5, "Incredible coach!");
        assertNotNull(rating);
        assertTrue(rating.getRatingId().startsWith("RAT-"));
        assertEquals("EthanW", rating.getStudentUsername());
        assertEquals("ProfJane", rating.getInstructorName());
        assertEquals(5, rating.getScore());
        assertEquals("Incredible coach!", rating.getFeedback());

        List<InstructorRating> janeRatings = ratingManager.getRatingsForInstructor("ProfJane");
        assertTrue(janeRatings.stream().anyMatch(r -> "EthanW".equals(r.getStudentUsername())));
    }

    @Test
    public void testAddRatingInvalidScoreThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            ratingManager.addRating("EthanW", "ProfJane", "Boxing", 0, "Too low");
        });

        assertThrows(IllegalArgumentException.class, () -> {
            ratingManager.addRating("EthanW", "ProfJane", "Boxing", 6, "Too high");
        });
    }

    @Test
    public void testAddRatingMissingFieldsThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            ratingManager.addRating("", "ProfJane", "Boxing", 5, "Good");
        });

        assertThrows(IllegalArgumentException.class, () -> {
            ratingManager.addRating("EthanW", "", "Boxing", 5, "Good");
        });

        assertThrows(IllegalArgumentException.class, () -> {
            ratingManager.addRating("EthanW", "ProfJane", "", 5, "Good");
        });
    }

    @Test
    public void testGetAverageScoreForInstructor() throws IOException {
        // Initial seed has ProfJane with score 5
        double initialAvg = ratingManager.getAverageScoreForInstructor("ProfJane");
        assertEquals(5.0, initialAvg, 0.01);

        // Add a 3-star rating
        ratingManager.addRating("SophiaV", "ProfJane", "Taekwondo", 3, "Decent class");
        double newAvg = ratingManager.getAverageScoreForInstructor("ProfJane");
        assertEquals(4.0, newAvg, 0.01); // (5 + 3) / 2 = 4.0

        // Non-existent instructor returns 0.0
        assertEquals(0.0, ratingManager.getAverageScoreForInstructor("NonExistent"), 0.01);
    }

    @Test
    public void testSearchRatings() throws IOException {
        List<InstructorRating> results = ratingManager.searchRatings("ProfJane");
        assertFalse(results.isEmpty());
        assertEquals("ProfJane", results.get(0).getInstructorName());

        List<InstructorRating> byClass = ratingManager.searchRatings("Judo");
        assertFalse(byClass.isEmpty());
    }

    @Test
    public void testDuplicateRatingThrowsException() throws IOException {
        ratingManager.addRating("EthanW", "ProfJane", "Boxing Basics", 5, "Great!");
        assertTrue(ratingManager.hasRated("ethanw", "profjane", "boxing basics"));

        assertThrows(IllegalStateException.class, () -> {
            ratingManager.addRating("EthanW", "ProfJane", "Boxing Basics", 4, "Second rating");
        });
    }

    @Test
    public void testAddRatingRequiresRegisteredNonCancelledBooking() throws IOException {
        BookingManager bookingManager = new BookingManager(tempDir.resolve("BookingsRatingTest.txt"));
        ClassSchedule cs = new ClassSchedule("CLS-9001", "Aikido Flow", "Aikido", "ProfJane",
                "2026-12-05", "14:00 - 15:30", 130.0, 15, "AVAILABLE");

        // Student has not booked Aikido Flow
        assertThrows(IllegalStateException.class, () -> {
            ratingManager.addRating("NewStudent", "ProfJane", "Aikido Flow", 5, "Nice", bookingManager);
        });

        // Student books and cancels -> still cannot rate
        var booking = bookingManager.bookClass("NewStudent", cs);
        bookingManager.cancelBooking(booking.getBookingId());
        assertThrows(IllegalStateException.class, () -> {
            ratingManager.addRating("NewStudent", "ProfJane", "Aikido Flow", 5, "Nice", bookingManager);
        });

        // Student re-books (UNPAID) -> still cannot rate until paid
        var unpaidBooking = bookingManager.bookClass("NewStudent", cs);
        assertThrows(IllegalStateException.class, () -> {
            ratingManager.addRating("NewStudent", "ProfJane", "Aikido Flow", 5, "Nice", bookingManager);
        });
        assertThrows(IllegalStateException.class, () -> {
            ratingManager.addRatingForBooking("NewStudent", unpaidBooking.getBookingId(), 5, "Nice", bookingManager);
        });

        // Student pays for booking -> now allowed
        bookingManager.updatePaymentStatus(unpaidBooking.getBookingId(), "PAID");
        InstructorRating rating = ratingManager.addRating("NewStudent", "ProfJane", "Aikido Flow", 5, "Loved it!", bookingManager);
        assertNotNull(rating);
        assertEquals("Aikido Flow", rating.getClassName());
    }

    @Test
    public void testAddRatingForBookingAllowsDifferentSessionsAndBlocksSameBooking() throws IOException {
        BookingManager bookingManager = new BookingManager(tempDir.resolve("BookingsSessionRatingTest.txt"));
        ClassSchedule session1 = new ClassSchedule("CLS-S1", "Judo Fundamentals", "Judo", "ProfJane",
                "2026-12-05", "10:00 - 11:30", 120.0, 15, "AVAILABLE");
        ClassSchedule session2 = new ClassSchedule("CLS-S2", "Judo Fundamentals", "Judo", "ProfJane",
                "2026-12-12", "10:00 - 11:30", 120.0, 15, "AVAILABLE");

        var b1 = bookingManager.bookClass("MultiStudent", session1);
        var b2 = bookingManager.bookClass("MultiStudent", session2);
        bookingManager.updatePaymentStatus(b1.getBookingId(), "PAID");
        bookingManager.updatePaymentStatus(b2.getBookingId(), "PAID");

        InstructorRating r1 = ratingManager.addRatingForBooking("MultiStudent", b1.getBookingId(), 4, "Good first class", bookingManager);
        assertEquals(b1.getBookingId(), r1.getBookingId());

        // Same student, same instructor, same class name, different booking/date -> allowed
        InstructorRating r2 = ratingManager.addRatingForBooking("MultiStudent", b2.getBookingId(), 5, "Even better today!", bookingManager);
        assertEquals(b2.getBookingId(), r2.getBookingId());

        // Re-rating the same bookingId -> blocked
        assertThrows(IllegalStateException.class, () -> {
            ratingManager.addRatingForBooking("MultiStudent", b1.getBookingId(), 3, "Duplicate", bookingManager);
        });
    }

    @Test
    public void testExpiredRatingWindowThrows() throws IOException {
        BookingManager bookingManager = new BookingManager(tempDir.resolve("BookingsExpiredRatingTest.txt"));
        String oldDate = java.time.LocalDate.now().minusDays(20).toString();
        com.cakwei.self.defence.academy.ms.ClassBooking oldBooking =
                new com.cakwei.self.defence.academy.ms.ClassBooking("BKG-OLD1", "OldStudent", "CLS-OLD1",
                        "Judo", "ProfJane", oldDate, "10:00 - 11:30", 120.0,
                        "BOOKED", "PAID", "PRESENT", "2026-10-01 09:00:00");
        bookingManager.saveBooking(oldBooking);

        assertThrows(IllegalStateException.class, () -> {
            ratingManager.addRatingForBooking("OldStudent", "BKG-OLD1", 5, "Late review", bookingManager);
        });
    }
}

