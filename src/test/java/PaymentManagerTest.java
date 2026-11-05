import com.cakwei.self.defence.academy.ms.ClassBooking;
import com.cakwei.self.defence.academy.ms.Payment;
import com.cakwei.self.defence.academy.ms.RevenueReport;
import com.cakwei.self.defence.academy.ms.managers.BookingManager;
import com.cakwei.self.defence.academy.ms.managers.PaymentManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class PaymentManagerTest {

    @TempDir
    Path tempDir;

    private PaymentManager paymentManager;
    private BookingManager bookingManager;
    private RevenueReport revenueReport;

    @BeforeEach
    public void setUp() {
        Path bookingDb = tempDir.resolve("BookingsTest.txt");
        Path paymentDb = tempDir.resolve("PaymentsTest.txt");
        Path revenueDb = tempDir.resolve("RevenueTest.txt");

        bookingManager = new BookingManager(bookingDb);
        paymentManager = new PaymentManager(paymentDb, bookingManager);
        revenueReport = new RevenueReport(2026, null, revenueDb);
    }

    @Test
    public void testAutoSeedsInitialPayment() throws IOException {
        List<Payment> payments = paymentManager.getAllPayments();
        assertFalse(payments.isEmpty());
        assertEquals("AlexM", payments.get(0).getStudentUsername());
    }

    @Test
    public void testProcessPaymentSuccessAndRevenueSync() throws IOException {
        // Create an unpaid booking
        ClassBooking booking = new ClassBooking("BKG-7777", "AlexM", "CLS-1002", "Karate Advanced Kata",
                "DrAlan", "2026-11-16", "14:00 - 15:30", 150.00, "BOOKED", "UNPAID", "PENDING", "2026-11-01 10:00:00");
        bookingManager.saveBooking(booking);

        Payment payment = paymentManager.processPayment(booking, "Credit Card", revenueReport);
        assertNotNull(payment);
        assertEquals("BKG-7777", payment.getBookingId());
        assertEquals("AlexM", payment.getStudentUsername());
        assertEquals(150.00, payment.getAmount());
        assertEquals("Credit Card", payment.getPaymentMethod());
        assertEquals("SUCCESS", payment.getStatus());

        // Verify booking status was updated to PAID
        ClassBooking updatedBooking = bookingManager.getBookingById("BKG-7777");
        assertEquals("PAID", updatedBooking.getPaymentStatus());

        // Verify synced into Revenue report
        List<RevenueReport> revRecords = revenueReport.loadAllRecords();
        boolean foundInRevenue = revRecords.stream().anyMatch(r -> "BKG-7777".equals(r.getRegistrationId()));
        assertTrue(foundInRevenue, "Processed payment should be present in Revenue report records");
    }

    @Test
    public void testCannotPayForAlreadyPaidBooking() {
        ClassBooking booking = new ClassBooking("BKG-8888", "AlexM", "CLS-1001", "Judo Fundamentals",
                "ProfJane", "2026-11-15", "10:00 - 11:30", 120.00, "BOOKED", "PAID", "PENDING", "2026-11-01 10:00:00");

        assertThrows(IllegalArgumentException.class, () -> {
            paymentManager.processPayment(booking, "Cash", revenueReport);
        });
    }

    @Test
    public void testCannotPayForCancelledBooking() {
        ClassBooking booking = new ClassBooking("BKG-8889", "AlexM", "CLS-1001", "Judo Fundamentals",
                "ProfJane", "2026-11-15", "10:00 - 11:30", 120.00, "CANCELLED", "UNPAID", "PENDING", "2026-11-01 10:00:00");

        assertThrows(IllegalArgumentException.class, () -> {
            paymentManager.processPayment(booking, "Cash", revenueReport);
        });
    }

    @Test
    public void testSearchPayments() throws IOException {
        List<Payment> results = paymentManager.searchPayments("AlexM", "Judo");
        assertFalse(results.isEmpty());
        assertEquals("Judo Fundamentals", results.get(0).getClassName());

        List<Payment> byMethod = paymentManager.searchPayments("AlexM", "Credit Card");
        assertFalse(byMethod.isEmpty());
    }
}

