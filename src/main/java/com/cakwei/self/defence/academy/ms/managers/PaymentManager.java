package com.cakwei.self.defence.academy.ms.managers;

import com.cakwei.self.defence.academy.ms.ClassBooking;
import com.cakwei.self.defence.academy.ms.Payment;
import com.cakwei.self.defence.academy.ms.RevenueReport;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PaymentManager {

    public static final Path DEFAULT_DB_PATH = Path.of("src/main/java/com/cakwei/self/defence/academy/ms/db/Payments.txt");
    private static final String CSV_HEADER = "paymentId,bookingId,studentUsername,className,amount,paymentDate,paymentMethod,status";

    private final Path dbPath;
    private final BookingManager bookingManager;

    public PaymentManager() {
        this(DEFAULT_DB_PATH, new BookingManager());
    }

    public PaymentManager(Path dbPath, BookingManager bookingManager) {
        this.dbPath = dbPath;
        this.bookingManager = bookingManager;
        initDefaultPayments();
    }

    public Path getDbPath() {
        return dbPath;
    }

    private void initDefaultPayments() {
        try {
            if (dbPath.getParent() != null && !Files.exists(dbPath.getParent())) {
                Files.createDirectories(dbPath.getParent());
            }
            if (!Files.exists(dbPath) || Files.size(dbPath) == 0) {
                List<Payment> seeds = new ArrayList<>();
                seeds.add(new Payment("PAY-1001", "BKG-1001", "AlexM", "Judo Fundamentals", 120.00, "2026-10-05", "Credit Card", "SUCCESS"));
                seeds.add(new Payment("PAY-1002", "BKG-1004", "EthanW", "Judo Fundamentals", 120.00, "2026-11-05", "Cash", "SUCCESS"));
                saveAllPayments(seeds);
            }
        } catch (IOException e) {
            System.err.println("Failed to seed initial payments: " + e.getMessage());
        }
    }

    public List<Payment> getAllPayments() throws IOException {
        List<Payment> list = new ArrayList<>();
        if (!Files.exists(dbPath)) {
            return list;
        }

        List<String> lines = Files.readAllLines(dbPath);
        for (String line : lines) {
            if (line.isBlank() || line.startsWith("paymentId,")) {
                continue;
            }
            Payment p = Payment.fromCsvLine(line);
            if (p != null) {
                list.add(p);
            }
        }
        return list;
    }

    public List<Payment> getPaymentsByStudent(String studentUsername) throws IOException {
        List<Payment> result = new ArrayList<>();
        if (studentUsername == null || studentUsername.isBlank()) {
            return result;
        }
        for (Payment p : getAllPayments()) {
            if (studentUsername.equalsIgnoreCase(p.getStudentUsername())) {
                result.add(p);
            }
        }
        return result;
    }

    public Payment processPayment(ClassBooking booking, String paymentMethod, RevenueReport revenueService) throws IOException {
        if (booking == null) {
            throw new IllegalArgumentException("Booking cannot be null.");
        }
        if ("PAID".equalsIgnoreCase(booking.getPaymentStatus())) {
            throw new IllegalArgumentException("Booking is already paid.");
        }
        if ("CANCELLED".equalsIgnoreCase(booking.getStatus())) {
            throw new IllegalArgumentException("Cannot pay for a cancelled booking.");
        }
        if (paymentMethod == null || paymentMethod.isBlank()) {
            paymentMethod = "Credit Card";
        }

        long count = getAllPayments().size() + 1001;
        String paymentId = "PAY-" + count;
        String today = LocalDate.now().toString();

        Payment payment = new Payment(
                paymentId,
                booking.getBookingId(),
                booking.getStudentUsername(),
                booking.getClassName(),
                booking.getFee(),
                today,
                paymentMethod,
                "SUCCESS"
        );

        // Save payment record
        savePayment(payment);

        // Update booking payment status
        bookingManager.updatePaymentStatus(booking.getBookingId(), "PAID");

        // Sync to Revenue report so manager can see it
        if (revenueService != null) {
            RevenueReport revRecord = new RevenueReport(
                    booking.getBookingId(),
                    booking.getStudentUsername(),
                    booking.getClassName(),
                    booking.getFee(),
                    today
            );
            revenueService.saveRecord(revRecord);
        }

        return payment;
    }

    public List<Payment> searchPayments(String studentUsername, String query) throws IOException {
        List<Payment> myPayments = getPaymentsByStudent(studentUsername);
        return filterPaymentsList(myPayments, query, null);
    }

    public List<Payment> searchAllPayments(String query, String statusFilter) throws IOException {
        return filterPaymentsList(getAllPayments(), query, statusFilter);
    }

    private List<Payment> filterPaymentsList(List<Payment> source, String query, String statusFilter) {
        String q = (query != null) ? query.trim().toLowerCase() : "";
        String status = (statusFilter != null) ? statusFilter.trim() : "";
        boolean filterByStatus = !status.isEmpty() && !status.equalsIgnoreCase("All") && !status.equalsIgnoreCase("All Statuses");

        List<Payment> results = new ArrayList<>();
        for (Payment p : source) {
            if (filterByStatus && !status.equalsIgnoreCase(p.getStatus())) {
                continue;
            }
            if (!q.isEmpty()) {
                boolean matches = p.getPaymentId().toLowerCase().contains(q)
                        || p.getBookingId().toLowerCase().contains(q)
                        || p.getStudentUsername().toLowerCase().contains(q)
                        || p.getClassName().toLowerCase().contains(q)
                        || p.getPaymentMethod().toLowerCase().contains(q)
                        || p.getPaymentDate().toLowerCase().contains(q);
                if (!matches) {
                    continue;
                }
            }
            results.add(p);
        }
        return results;
    }

    public double calculateTotalAmount(List<Payment> payments) {
        if (payments == null) {
            return 0.0;
        }
        double total = 0.0;
        for (Payment p : payments) {
            if ("SUCCESS".equalsIgnoreCase(p.getStatus()) || "PAID".equalsIgnoreCase(p.getStatus())) {
                total += p.getAmount();
            }
        }
        return total;
    }

    public void savePayment(Payment payment) throws IOException {
        if (payment == null) {
            throw new IllegalArgumentException("Payment cannot be null.");
        }
        if (dbPath.getParent() != null && !Files.exists(dbPath.getParent())) {
            Files.createDirectories(dbPath.getParent());
        }
        if (!Files.exists(dbPath)) {
            Files.writeString(dbPath, CSV_HEADER + System.lineSeparator(), StandardOpenOption.CREATE);
        }
        Files.writeString(dbPath, payment.toCsvLine(), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    public void saveAllPayments(List<Payment> list) throws IOException {
        if (dbPath.getParent() != null && !Files.exists(dbPath.getParent())) {
            Files.createDirectories(dbPath.getParent());
        }
        StringBuilder sb = new StringBuilder(CSV_HEADER).append(System.lineSeparator());
        for (Payment p : list) {
            sb.append(p.toCsvLine());
        }
        Files.writeString(dbPath, sb.toString(), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }
}

