package com.cakwei.self.defence.academy.ms.managers;

import com.cakwei.self.defence.academy.ms.ClassBooking;
import com.cakwei.self.defence.academy.ms.ClassSchedule;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class BookingManager {

    public static final Path DEFAULT_DB_PATH = Path.of("src/main/java/com/cakwei/self/defence/academy/ms/db/Bookings.txt");
    public static final int UNPAID_EXPIRY_HOURS = 24;
    public static final int RESCHEDULE_CUTOFF_HOURS = 24;
    private static final DateTimeFormatter CREATED_AT_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final String CSV_HEADER = "bookingId,studentUsername,classId,className,instructorName,scheduleDate,scheduleTime,fee,status,paymentStatus,attendanceStatus,bookingCreatedAt";

    private final Path dbPath;

    public BookingManager() {
        this(DEFAULT_DB_PATH);
    }

    public BookingManager(Path dbPath) {
        this.dbPath = dbPath;
        initDefaultBookings();
    }

    public Path getDbPath() {
        return dbPath;
    }

    private void initDefaultBookings() {
        try {
            if (dbPath.getParent() != null && !Files.exists(dbPath.getParent())) {
                Files.createDirectories(dbPath.getParent());
            }
            if (!Files.exists(dbPath) || Files.size(dbPath) == 0) {
                List<ClassBooking> seeds = new ArrayList<>();
                // Past attended class for AlexM to allow rating
                seeds.add(new ClassBooking("BKG-1001", "AlexM", "CLS-1001", "Judo Fundamentals", "ProfJane",
                        "2026-11-15", "10:00 - 11:30", 120.00, "BOOKED", "PAID", "PRESENT", "2026-11-10 10:00:00"));
                // Upcoming booked and unpaid class for AlexM
                seeds.add(new ClassBooking("BKG-1002", "AlexM", "CLS-1002", "Karate Advanced Kata", "DrAlan",
                        "2027-01-12", "14:00 - 15:30", 150.00, "BOOKED", "UNPAID", "PENDING", "2026-11-23 12:00:00"));
                // Upcoming booked class for LiamK
                seeds.add(new ClassBooking("BKG-1003", "LiamK", "CLS-1003", "Taekwondo Sparring", "ProfJane",
                        "2027-01-15", "09:00 - 10:30", 140.00, "BOOKED", "UNPAID", "PENDING", "2026-11-23 12:00:00"));
                // Paid booking for EthanW
                seeds.add(new ClassBooking("BKG-1004", "EthanW", "CLS-1001", "Judo Fundamentals", "ProfJane",
                        "2027-01-10", "10:00 - 11:30", 120.00, "BOOKED", "PAID", "PENDING", "2026-11-20 14:14:23"));
                saveAllBookings(seeds);
            }
        } catch (IOException e) {
            System.err.println("Failed to seed initial bookings: " + e.getMessage());
        }
    }

    public List<ClassBooking> getAllBookings() throws IOException {
        List<ClassBooking> bookings = new ArrayList<>();
        if (!Files.exists(dbPath)) {
            return bookings;
        }

        List<String> lines = Files.readAllLines(dbPath);
        for (String line : lines) {
            if (line.isBlank() || line.startsWith("bookingId,")) {
                continue;
            }
            ClassBooking cb = ClassBooking.fromCsvLine(line);
            if (cb != null) {
                bookings.add(cb);
            }
        }
        return bookings;
    }

    public List<ClassBooking> getBookingsByStudent(String studentUsername) throws IOException {
        List<ClassBooking> result = new ArrayList<>();
        if (studentUsername == null || studentUsername.isBlank()) {
            return result;
        }
        for (ClassBooking cb : getAllBookings()) {
            if (studentUsername.equalsIgnoreCase(cb.getStudentUsername())) {
                result.add(cb);
            }
        }
        return result;
    }

    public ClassBooking getBookingById(String bookingId) throws IOException {
        if (bookingId == null || bookingId.isBlank()) {
            return null;
        }
        for (ClassBooking cb : getAllBookings()) {
            if (cb.getBookingId().equalsIgnoreCase(bookingId.trim())) {
                return cb;
            }
        }
        return null;
    }

    public int getEnrolledCount(String classId) throws IOException {
        if (classId == null || classId.isBlank()) {
            return 0;
        }
        int count = 0;
        for (ClassBooking cb : getAllBookings()) {
            if (classId.equalsIgnoreCase(cb.getClassId()) && !"CANCELLED".equalsIgnoreCase(cb.getStatus())) {
                count++;
            }
        }
        return count;
    }

    public int getRemainingSeats(ClassSchedule cs) throws IOException {
        if (cs == null) {
            return 0;
        }
        return Math.max(0, cs.getCapacity() - getEnrolledCount(cs.getClassId()));
    }

    public ClassBooking bookClass(String studentUsername, ClassSchedule cs) throws IOException {
        if (studentUsername == null || studentUsername.isBlank()) {
            throw new IllegalArgumentException("Student username cannot be empty.");
        }
        if (cs == null) {
            throw new IllegalArgumentException("Class schedule cannot be null.");
        }
        if ("CANCELLED".equalsIgnoreCase(cs.getStatus()) || "EXPIRED".equalsIgnoreCase(cs.getStatus())
                || ClassManager.isPastClass(cs)) {
            throw new IllegalStateException("Cannot book a past or unavailable class.");
        }

        // Live capacity check & locking
        int enrolled = getEnrolledCount(cs.getClassId());
        if (enrolled >= cs.getCapacity() || "FULL".equalsIgnoreCase(cs.getStatus())) {
            throw new IllegalStateException("Class is fully booked (" + cs.getCapacity() + "/" + cs.getCapacity() + " seats taken).");
        }

        // Check if student already has an active booking for this class
        for (ClassBooking existing : getBookingsByStudent(studentUsername)) {
            if (existing.getClassId().equalsIgnoreCase(cs.getClassId())
                    && !"CANCELLED".equalsIgnoreCase(existing.getStatus())) {
                throw new IllegalArgumentException("You have already booked this class (" + cs.getClassName() + ").");
            }
        }

        long count = getAllBookings().size() + 1001;
        String bookingId = "BKG-" + count;
        String createdAt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        ClassBooking booking = new ClassBooking(
                bookingId,
                studentUsername.trim(),
                cs.getClassId(),
                cs.getClassName(),
                cs.getInstructorName(),
                cs.getScheduleDate(),
                cs.getScheduleTime(),
                cs.getFee(),
                "BOOKED",
                "UNPAID",
                "PENDING",
                createdAt
        );

        saveBooking(booking);
        return booking;
    }

    public boolean rescheduleBooking(String bookingId, ClassSchedule newClassSchedule) throws IOException {
        if (bookingId == null || newClassSchedule == null) {
            return false;
        }
        if ("CANCELLED".equalsIgnoreCase(newClassSchedule.getStatus())
                || "EXPIRED".equalsIgnoreCase(newClassSchedule.getStatus())
                || ClassManager.isPastClass(newClassSchedule)) {
            throw new IllegalStateException("Cannot reschedule into a past or unavailable class.");
        }

        int targetEnrolled = getEnrolledCount(newClassSchedule.getClassId());
        if (targetEnrolled >= newClassSchedule.getCapacity() || "FULL".equalsIgnoreCase(newClassSchedule.getStatus())) {
            throw new IllegalStateException("Cannot reschedule: destination class is fully booked.");
        }

        List<ClassBooking> all = getAllBookings();
        ClassBooking targetBooking = null;
        for (ClassBooking cb : all) {
            if (cb.getBookingId().equalsIgnoreCase(bookingId.trim())) {
                targetBooking = cb;
                break;
            }
        }
        if (targetBooking == null) {
            return false;
        }
        if ("CANCELLED".equalsIgnoreCase(targetBooking.getStatus())) {
            throw new IllegalArgumentException("Cannot reschedule a cancelled booking.");
        }
        if ("PRESENT".equalsIgnoreCase(targetBooking.getAttendanceStatus())
                || "LATE".equalsIgnoreCase(targetBooking.getAttendanceStatus())) {
            throw new IllegalStateException("Cannot reschedule a class after attendance has been marked ("
                    + targetBooking.getAttendanceStatus() + ").");
        }
        if (isWithinCutoff(targetBooking.getScheduleDate(), targetBooking.getScheduleTime())) {
            throw new IllegalStateException("Cannot reschedule within " + RESCHEDULE_CUTOFF_HOURS
                    + " hours of the class start time.");
        }
        for (ClassBooking cb : all) {
            if (!cb.getBookingId().equalsIgnoreCase(targetBooking.getBookingId())
                    && cb.getStudentUsername().equalsIgnoreCase(targetBooking.getStudentUsername())
                    && cb.getClassId().equalsIgnoreCase(newClassSchedule.getClassId())
                    && !"CANCELLED".equalsIgnoreCase(cb.getStatus())) {
                throw new IllegalStateException("You already have an active booking for " + newClassSchedule.getClassName() + ".");
            }
        }

        double currentFee = targetBooking.getFee();
        double newFee = newClassSchedule.getFee();
        boolean isPaid = "PAID".equalsIgnoreCase(targetBooking.getPaymentStatus());

        targetBooking.setClassId(newClassSchedule.getClassId());
        targetBooking.setClassName(newClassSchedule.getClassName());
        targetBooking.setInstructorName(newClassSchedule.getInstructorName());
        targetBooking.setScheduleDate(newClassSchedule.getScheduleDate());
        targetBooking.setScheduleTime(newClassSchedule.getScheduleTime());
        if (isPaid && newFee > currentFee) {
            targetBooking.setFee(newFee - currentFee);
            targetBooking.setPaymentStatus("UNPAID");
            targetBooking.setBookingCreatedAt(LocalDateTime.now().format(CREATED_AT_FMT));
        } else {
            targetBooking.setFee(newFee);
        }
        targetBooking.setStatus("RESCHEDULED");
        saveAllBookings(all);
        return true;
    }

    public boolean cancelBooking(String bookingId) throws IOException {
        if (bookingId == null || bookingId.isBlank()) {
            return false;
        }
        List<ClassBooking> all = getAllBookings();
        boolean found = false;
        for (int i = 0; i < all.size(); i++) {
            ClassBooking cb = all.get(i);
            if (cb.getBookingId().equalsIgnoreCase(bookingId.trim())) {
                if ("CANCELLED".equalsIgnoreCase(cb.getStatus())) {
                    return true;
                }
                if (isWithinCutoff(cb.getScheduleDate(), cb.getScheduleTime())) {
                    throw new IllegalStateException("Cannot cancel within " + RESCHEDULE_CUTOFF_HOURS
                            + " hours of the class start time.");
                }
                cb.setStatus("CANCELLED");
                found = true;
                break;
            }
        }
        if (found) {
            saveAllBookings(all);
        }
        return found;
    }

    public boolean updatePaymentStatus(String bookingId, String paymentStatus) throws IOException {
        if (bookingId == null || paymentStatus == null) {
            return false;
        }
        List<ClassBooking> all = getAllBookings();
        boolean found = false;
        for (int i = 0; i < all.size(); i++) {
            ClassBooking cb = all.get(i);
            if (cb.getBookingId().equalsIgnoreCase(bookingId.trim())) {
                cb.setPaymentStatus(paymentStatus);
                found = true;
                break;
            }
        }
        if (found) {
            saveAllBookings(all);
        }
        return found;
    }

    public List<ClassBooking> searchBookings(String studentUsername, String query) throws IOException {
        List<ClassBooking> myBookings = getBookingsByStudent(studentUsername);
        if (query == null || query.isBlank()) {
            return myBookings;
        }
        String q = query.trim().toLowerCase();
        List<ClassBooking> filtered = new ArrayList<>();
        for (ClassBooking cb : myBookings) {
            if (cb.getClassName().toLowerCase().contains(q)
                    || cb.getInstructorName().toLowerCase().contains(q)
                    || cb.getScheduleDate().toLowerCase().contains(q)
                    || cb.getStatus().toLowerCase().contains(q)
                    || cb.getPaymentStatus().toLowerCase().contains(q)) {
                filtered.add(cb);
            }
        }
        return filtered;
    }

    public boolean updateAttendanceStatus(String bookingId, String attendanceStatus) throws IOException {
        if (bookingId == null || bookingId.isBlank()) {
            throw new IllegalArgumentException("Booking ID cannot be empty.");
        }
        if (attendanceStatus == null || attendanceStatus.isBlank()) {
            throw new IllegalArgumentException("Attendance status cannot be empty.");
        }
        String normalized = attendanceStatus.trim().toUpperCase();
        if (!normalized.equals("PENDING") && !normalized.equals("PRESENT")
                && !normalized.equals("ABSENT") && !normalized.equals("LATE")) {
            throw new IllegalArgumentException("Invalid attendance status: " + attendanceStatus);
        }

        List<ClassBooking> all = getAllBookings();
        boolean found = false;
        for (ClassBooking cb : all) {
            if (cb.getBookingId().equalsIgnoreCase(bookingId.trim())) {
                if ("CANCELLED".equalsIgnoreCase(cb.getStatus())) {
                    throw new IllegalArgumentException("Cannot mark attendance for a cancelled booking.");
                }
                if (("PRESENT".equals(normalized) || "LATE".equals(normalized))
                        && !"PAID".equalsIgnoreCase(cb.getPaymentStatus())) {
                    throw new IllegalStateException("Cannot mark " + normalized + " for an UNPAID booking.");
                }
                cb.setAttendanceStatus(normalized);
                found = true;
                break;
            }
        }
        if (found) {
            saveAllBookings(all);
        }
        return found;
    }

    public int autoCancelExpiredUnpaidBookings() throws IOException {
        return autoCancelExpiredUnpaidBookings(null);
    }

    public int autoCancelExpiredUnpaidBookings(ClassManager classManager) throws IOException {
        List<ClassBooking> all = getAllBookings();
        LocalDateTime now = LocalDateTime.now();
        int cancelledCount = 0;
        for (ClassBooking cb : all) {
            if (!"CANCELLED".equalsIgnoreCase(cb.getStatus())
                    && "UNPAID".equalsIgnoreCase(cb.getPaymentStatus())
                    && cb.getBookingCreatedAt() != null && !cb.getBookingCreatedAt().isBlank()) {
                try {
                    LocalDateTime created = LocalDateTime.parse(cb.getBookingCreatedAt().trim(), CREATED_AT_FMT);
                    if (now.isAfter(created.plusHours(UNPAID_EXPIRY_HOURS))) {
                        cb.setStatus("CANCELLED");
                        cancelledCount++;
                    }
                } catch (DateTimeParseException ignored) {
                }
            }
        }
        if (cancelledCount > 0) {
            saveAllBookings(all);
            if (classManager != null) {
                for (ClassSchedule cs : classManager.getAllClasses()) {
                    classManager.syncClassStatus(cs.getClassId(), getEnrolledCount(cs.getClassId()));
                }
            }
        }
        return cancelledCount;
    }

    public int autoClosePastPendingAttendance() throws IOException {
        List<ClassBooking> all = getAllBookings();
        LocalDate today = LocalDate.now();
        int closedCount = 0;
        for (ClassBooking cb : all) {
            if (!"CANCELLED".equalsIgnoreCase(cb.getStatus())
                    && "PENDING".equalsIgnoreCase(cb.getAttendanceStatus())
                    && cb.getScheduleDate() != null && !cb.getScheduleDate().isBlank()) {
                try {
                    LocalDate classDate = LocalDate.parse(cb.getScheduleDate().trim());
                    if (classDate.isBefore(today)) {
                        cb.setAttendanceStatus("ABSENT");
                        closedCount++;
                    }
                } catch (DateTimeParseException ignored) {
                }
            }
        }
        if (closedCount > 0) {
            saveAllBookings(all);
        }
        return closedCount;
    }

    private boolean isWithinCutoff(String scheduleDate, String scheduleTime) {
        LocalDateTime classStart = parseClassStart(scheduleDate, scheduleTime);
        if (classStart == null) {
            return false;
        }
        return LocalDateTime.now().isAfter(classStart.minusHours(RESCHEDULE_CUTOFF_HOURS));
    }

    private LocalDateTime parseClassStart(String scheduleDate, String scheduleTime) {
        if (scheduleDate == null || scheduleDate.isBlank()) {
            return null;
        }
        try {
            LocalDate date = LocalDate.parse(scheduleDate.trim());
            LocalTime time = LocalTime.MIDNIGHT;
            if (scheduleTime != null && !scheduleTime.isBlank()) {
                String startPart = scheduleTime.split("-")[0].trim();
                try {
                    time = LocalTime.parse(startPart, DateTimeFormatter.ofPattern("HH:mm"));
                } catch (DateTimeParseException ignored) {
                }
            }
            return LocalDateTime.of(date, time);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public List<ClassBooking> searchBookingsForAttendance(String classFilter, String statusFilter, String query) throws IOException {
        List<ClassBooking> all = getAllBookings();
        String cls = (classFilter != null) ? classFilter.trim() : "";
        boolean filterByClass = !cls.isEmpty() && !cls.equalsIgnoreCase("All Classes");

        String status = (statusFilter != null) ? statusFilter.trim() : "";
        boolean filterByStatus = !status.isEmpty() && !status.equalsIgnoreCase("All Statuses") && !status.equalsIgnoreCase("All");

        String q = (query != null) ? query.trim().toLowerCase() : "";

        List<ClassBooking> results = new ArrayList<>();
        for (ClassBooking cb : all) {
            if ("CANCELLED".equalsIgnoreCase(cb.getStatus())) {
                continue;
            }
            if (filterByClass && !cls.equalsIgnoreCase(cb.getClassName())) {
                continue;
            }
            if (filterByStatus && !status.equalsIgnoreCase(cb.getAttendanceStatus())) {
                continue;
            }
            if (!q.isEmpty()) {
                boolean matches = cb.getBookingId().toLowerCase().contains(q)
                        || cb.getStudentUsername().toLowerCase().contains(q)
                        || cb.getClassName().toLowerCase().contains(q)
                        || cb.getInstructorName().toLowerCase().contains(q)
                        || cb.getScheduleDate().toLowerCase().contains(q);
                if (!matches) {
                    continue;
                }
            }
            results.add(cb);
        }
        return results;
    }

    public void saveBooking(ClassBooking booking) throws IOException {
        if (booking == null) {
            throw new IllegalArgumentException("Booking cannot be null.");
        }
        if (dbPath.getParent() != null && !Files.exists(dbPath.getParent())) {
            Files.createDirectories(dbPath.getParent());
        }
        if (!Files.exists(dbPath)) {
            Files.writeString(dbPath, CSV_HEADER + System.lineSeparator(), StandardOpenOption.CREATE);
        }
        Files.writeString(dbPath, booking.toCsvLine(), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    public void saveAllBookings(List<ClassBooking> list) throws IOException {
        if (dbPath.getParent() != null && !Files.exists(dbPath.getParent())) {
            Files.createDirectories(dbPath.getParent());
        }
        StringBuilder sb = new StringBuilder(CSV_HEADER).append(System.lineSeparator());
        for (ClassBooking cb : list) {
            sb.append(cb.toCsvLine());
        }
        Files.writeString(dbPath, sb.toString(), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }
}

