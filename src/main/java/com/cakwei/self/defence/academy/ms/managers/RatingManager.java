package com.cakwei.self.defence.academy.ms.managers;

import com.cakwei.self.defence.academy.ms.ClassBooking;
import com.cakwei.self.defence.academy.ms.InstructorRating;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class RatingManager {

    public static final Path DEFAULT_DB_PATH = Path.of("src/main/java/com/cakwei/self/defence/academy/ms/db/Ratings.txt");
    private static final String CSV_HEADER = "ratingId,studentUsername,instructorName,className,score,feedback,ratingDate,bookingId";

    private final Path dbPath;

    public RatingManager() {
        this(DEFAULT_DB_PATH);
    }

    public RatingManager(Path dbPath) {
        this.dbPath = dbPath;
        initDefaultRatings();
    }

    public Path getDbPath() {
        return dbPath;
    }

    private void initDefaultRatings() {
        try {
            if (dbPath.getParent() != null && !Files.exists(dbPath.getParent())) {
                Files.createDirectories(dbPath.getParent());
            }
            if (!Files.exists(dbPath) || Files.size(dbPath) == 0) {
                List<InstructorRating> seeds = new ArrayList<>();
                seeds.add(new InstructorRating("RAT-1001", "AlexM", "ProfJane", "Judo Fundamentals", 5, "Excellent technique and very patient!", "2026-10-06", "BKG-1001"));
                seeds.add(new InstructorRating("RAT-1002", "LiamK", "DrAlan", "Karate Advanced Kata", 4, "Challenging workout; great corrections on stances.", "2026-10-15", ""));
                saveAllRatings(seeds);
            }
        } catch (IOException e) {
            System.err.println("Failed to seed initial ratings: " + e.getMessage());
        }
    }

    public List<InstructorRating> getAllRatings() throws IOException {
        List<InstructorRating> list = new ArrayList<>();
        if (!Files.exists(dbPath)) {
            return list;
        }

        List<String> lines = Files.readAllLines(dbPath);
        for (String line : lines) {
            if (line.isBlank() || line.startsWith("ratingId,")) {
                continue;
            }
            InstructorRating r = InstructorRating.fromCsvLine(line);
            if (r != null) {
                list.add(r);
            }
        }
        return list;
    }

    public List<InstructorRating> getRatingsForInstructor(String instructorName) throws IOException {
        List<InstructorRating> result = new ArrayList<>();
        if (instructorName == null || instructorName.isBlank()) {
            return result;
        }
        for (InstructorRating r : getAllRatings()) {
            if (instructorName.equalsIgnoreCase(r.getInstructorName())) {
                result.add(r);
            }
        }
        return result;
    }

    public double getAverageScoreForInstructor(String instructorName) throws IOException {
        List<InstructorRating> list = getRatingsForInstructor(instructorName);
        if (list.isEmpty()) {
            return 0.0;
        }
        int total = 0;
        for (InstructorRating r : list) {
            total += r.getScore();
        }
        return (double) total / list.size();
    }

    public List<InstructorRating> getRatingsByStudent(String studentUsername) throws IOException {
        List<InstructorRating> result = new ArrayList<>();
        if (studentUsername == null || studentUsername.isBlank()) {
            return result;
        }
        for (InstructorRating r : getAllRatings()) {
            if (studentUsername.equalsIgnoreCase(r.getStudentUsername())) {
                result.add(r);
            }
        }
        return result;
    }

    public boolean hasRatedBooking(String bookingId) throws IOException {
        if (bookingId == null || bookingId.isBlank()) {
            return false;
        }
        String target = bookingId.trim();
        for (InstructorRating r : getAllRatings()) {
            if (target.equalsIgnoreCase(r.getBookingId())) {
                return true;
            }
        }
        return false;
    }

    public static final int RATING_WINDOW_DAYS = 14;

    public boolean isWithinRatingWindow(String scheduleDate) {
        if (scheduleDate == null || scheduleDate.isBlank()) {
            return true;
        }
        try {
            LocalDate classDate = LocalDate.parse(scheduleDate.trim());
            return !LocalDate.now().isAfter(classDate.plusDays(RATING_WINDOW_DAYS));
        } catch (Exception e) {
            return true;
        }
    }

    public InstructorRating addRatingForBooking(String studentUsername, String bookingId,
                                                int score, String feedback, BookingManager bookingManager) throws IOException {
        if (studentUsername == null || studentUsername.isBlank()) {
            throw new IllegalArgumentException("Student username cannot be empty.");
        }
        if (bookingId == null || bookingId.isBlank()) {
            throw new IllegalArgumentException("Booking ID cannot be empty.");
        }
        if (bookingManager == null) {
            throw new IllegalArgumentException("BookingManager cannot be null.");
        }
        if (score < 1 || score > 5) {
            throw new IllegalArgumentException("Rating score must be between 1 and 5.");
        }

        ClassBooking matched = null;
        for (ClassBooking cb : bookingManager.getBookingsByStudent(studentUsername.trim())) {
            if (bookingId.trim().equalsIgnoreCase(cb.getBookingId())) {
                matched = cb;
                break;
            }
        }
        if (matched == null || "CANCELLED".equalsIgnoreCase(matched.getStatus())) {
            throw new IllegalStateException("You can only rate classes you have an active booking for.");
        }
        if (!"PAID".equalsIgnoreCase(matched.getPaymentStatus())) {
            throw new IllegalStateException("You can only rate classes after completing payment for this booking (" + matched.getBookingId() + ").");
        }
        if (!isWithinRatingWindow(matched.getScheduleDate())) {
            throw new IllegalStateException("Rating window has expired. Ratings must be submitted within "
                    + RATING_WINDOW_DAYS + " days of the class date.");
        }
        if (hasRatedBooking(matched.getBookingId())) {
            throw new IllegalStateException("You have already submitted a rating for this booking (" + matched.getBookingId() + ").");
        }

        long count = getAllRatings().size() + 1001;
        String ratingId = "RAT-" + count;
        String today = LocalDate.now().toString();

        InstructorRating rating = new InstructorRating(
                ratingId,
                studentUsername.trim(),
                matched.getInstructorName().trim(),
                matched.getClassName().trim(),
                score,
                feedback,
                today,
                matched.getBookingId().trim()
        );

        saveRating(rating);
        return rating;
    }

    public boolean hasRated(String studentUsername, String instructorName, String className) throws IOException {
        if (studentUsername == null || instructorName == null || className == null) {
            return false;
        }
        String student = studentUsername.trim();
        String instructor = instructorName.trim();
        String cls = className.trim();
        for (InstructorRating r : getAllRatings()) {
            if (student.equalsIgnoreCase(r.getStudentUsername())
                    && instructor.equalsIgnoreCase(r.getInstructorName())
                    && cls.equalsIgnoreCase(r.getClassName())) {
                return true;
            }
        }
        return false;
    }

    public boolean hasRegisteredBooking(String studentUsername, String instructorName, String className,
                                        BookingManager bookingManager) throws IOException {
        if (studentUsername == null || instructorName == null || className == null || bookingManager == null) {
            return false;
        }
        String instructor = instructorName.trim();
        String cls = className.trim();
        for (ClassBooking cb : bookingManager.getBookingsByStudent(studentUsername.trim())) {
            if (!"CANCELLED".equalsIgnoreCase(cb.getStatus())
                    && "PAID".equalsIgnoreCase(cb.getPaymentStatus())
                    && instructor.equalsIgnoreCase(cb.getInstructorName())
                    && cls.equalsIgnoreCase(cb.getClassName())) {
                return true;
            }
        }
        return false;
    }

    public InstructorRating addRating(String studentUsername, String instructorName, String className,
                                     int score, String feedback, BookingManager bookingManager) throws IOException {
        if (studentUsername == null || studentUsername.isBlank()) {
            throw new IllegalArgumentException("Student username cannot be empty.");
        }
        if (instructorName == null || instructorName.isBlank()) {
            throw new IllegalArgumentException("Instructor name cannot be empty.");
        }
        if (className == null || className.isBlank()) {
            throw new IllegalArgumentException("Class name cannot be empty.");
        }
        if (bookingManager != null && !hasRegisteredBooking(studentUsername, instructorName, className, bookingManager)) {
            throw new IllegalStateException("You can only rate instructors and classes you have registered for.");
        }
        return addRating(studentUsername, instructorName, className, score, feedback);
    }

    public InstructorRating addRating(String studentUsername, String instructorName, String className,
                                     int score, String feedback) throws IOException {
        if (studentUsername == null || studentUsername.isBlank()) {
            throw new IllegalArgumentException("Student username cannot be empty.");
        }
        if (instructorName == null || instructorName.isBlank()) {
            throw new IllegalArgumentException("Instructor name cannot be empty.");
        }
        if (className == null || className.isBlank()) {
            throw new IllegalArgumentException("Class name cannot be empty.");
        }
        if (score < 1 || score > 5) {
            throw new IllegalArgumentException("Rating score must be between 1 and 5.");
        }
        if (hasRated(studentUsername, instructorName, className)) {
            throw new IllegalStateException("You have already submitted a rating for this instructor and class.");
        }

        long count = getAllRatings().size() + 1001;
        String ratingId = "RAT-" + count;
        String today = LocalDate.now().toString();

        InstructorRating rating = new InstructorRating(
                ratingId,
                studentUsername.trim(),
                instructorName.trim(),
                className.trim(),
                score,
                feedback,
                today
        );

        saveRating(rating);
        return rating;
    }

    public List<InstructorRating> searchRatings(String query) throws IOException {
        List<InstructorRating> all = getAllRatings();
        if (query == null || query.isBlank()) {
            return all;
        }
        String q = query.trim().toLowerCase();
        List<InstructorRating> result = new ArrayList<>();
        for (InstructorRating r : all) {
            if (r.getInstructorName().toLowerCase().contains(q)
                    || r.getClassName().toLowerCase().contains(q)
                    || r.getStudentUsername().toLowerCase().contains(q)
                    || r.getFeedback().toLowerCase().contains(q)) {
                result.add(r);
            }
        }
        return result;
    }

    public void saveRating(InstructorRating rating) throws IOException {
        if (rating == null) {
            throw new IllegalArgumentException("Rating cannot be null.");
        }
        if (dbPath.getParent() != null && !Files.exists(dbPath.getParent())) {
            Files.createDirectories(dbPath.getParent());
        }
        if (!Files.exists(dbPath)) {
            Files.writeString(dbPath, CSV_HEADER + System.lineSeparator(), StandardOpenOption.CREATE);
        }
        Files.writeString(dbPath, rating.toCsvLine(), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    public void saveAllRatings(List<InstructorRating> list) throws IOException {
        if (dbPath.getParent() != null && !Files.exists(dbPath.getParent())) {
            Files.createDirectories(dbPath.getParent());
        }
        StringBuilder sb = new StringBuilder(CSV_HEADER).append(System.lineSeparator());
        for (InstructorRating r : list) {
            sb.append(r.toCsvLine());
        }
        Files.writeString(dbPath, sb.toString(), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }
}

