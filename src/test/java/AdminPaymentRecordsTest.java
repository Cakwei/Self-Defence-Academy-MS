import com.cakwei.self.defence.academy.ms.Payment;
import com.cakwei.self.defence.academy.ms.managers.BookingManager;
import com.cakwei.self.defence.academy.ms.managers.PaymentManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class AdminPaymentRecordsTest {

    @TempDir
    Path tempDir;

    private PaymentManager paymentManager;

    @BeforeEach
    void setUp() throws IOException {
        Path paymentsDb = tempDir.resolve("Payments.txt");
        Path bookingsDb = tempDir.resolve("Bookings.txt");
        BookingManager bookingManager = new BookingManager(bookingsDb);
        paymentManager = new PaymentManager(paymentsDb, bookingManager);

        List<Payment> seeds = List.of(
            new Payment("PAY-2001", "BKG-2001", "AlexM", "Judo Fundamentals", 120.00, "2026-10-01", "Credit Card", "SUCCESS"),
            new Payment("PAY-2002", "BKG-2002", "SophiaV", "Karate Sparring", 150.00, "2026-10-02", "Online Banking", "PENDING"),
            new Payment("PAY-2003", "BKG-2003", "LiamK", "Krav Maga", 180.00, "2026-10-03", "Credit Card", "SUCCESS"),
            new Payment("PAY-2004", "BKG-2004", "AlexM", "Muay Thai", 140.00, "2026-10-04", "E-Wallet", "REFUNDED")
        );
        paymentManager.saveAllPayments(seeds);
    }

    @Test
    void testSearchAllPaymentsNoFilterReturnsAll() throws IOException {
        List<Payment> all = paymentManager.searchAllPayments("", "All Statuses");
        assertEquals(4, all.size());
    }

    @Test
    void testSearchAllPaymentsFilterByStatus() throws IOException {
        List<Payment> successOnly = paymentManager.searchAllPayments("", "SUCCESS");
        assertEquals(2, successOnly.size());
        assertTrue(successOnly.stream().allMatch(p -> "SUCCESS".equals(p.getStatus())));

        List<Payment> pendingOnly = paymentManager.searchAllPayments("", "PENDING");
        assertEquals(1, pendingOnly.size());
        assertEquals("PAY-2002", pendingOnly.get(0).getPaymentId());

        List<Payment> refundedOnly = paymentManager.searchAllPayments("", "REFUNDED");
        assertEquals(1, refundedOnly.size());
        assertEquals("PAY-2004", refundedOnly.get(0).getPaymentId());
    }

    @Test
    void testSearchAllPaymentsByStudentUsername() throws IOException {
        List<Payment> alexPayments = paymentManager.searchAllPayments("alexm", "All Statuses");
        assertEquals(2, alexPayments.size());
    }

    @Test
    void testSearchAllPaymentsCombinedQueryAndStatus() throws IOException {
        List<Payment> alexSuccess = paymentManager.searchAllPayments("AlexM", "SUCCESS");
        assertEquals(1, alexSuccess.size());
        assertEquals("PAY-2001", alexSuccess.get(0).getPaymentId());
    }

    @Test
    void testSearchAllPaymentsByClassName() throws IOException {
        List<Payment> kravPayments = paymentManager.searchAllPayments("Krav", "All Statuses");
        assertEquals(1, kravPayments.size());
        assertEquals("LiamK", kravPayments.get(0).getStudentUsername());
    }

    @Test
    void testCalculateTotalAmountCountsOnlySuccessOrPaid() throws IOException {
        List<Payment> all = paymentManager.searchAllPayments("", "All Statuses");
        double totalCollected = paymentManager.calculateTotalAmount(all);
        // 120.00 (SUCCESS) + 180.00 (SUCCESS) = 300.00; excludes 150.00 (PENDING) and 140.00 (REFUNDED)
        assertEquals(300.00, totalCollected, 0.001);
    }
}
