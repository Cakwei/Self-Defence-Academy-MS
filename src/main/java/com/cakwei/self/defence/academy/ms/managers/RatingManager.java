package com.cakwei.self.defence.academy.ms.managers;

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
    private static final String CSV_HEADER = "ratingId,studentUsername,instructorName,className,score,feedback,ratingDate";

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
                seeds.add(new InstructorRating("RAT-1001", "AlexM", "ProfJane", "Judo Fundamentals", 5, "Excellent technique and very patient!", "2026-10-06"));
                seeds.add(new InstructorRating("RAT-1002", "LiamK", "DrAlan", "Karate Advanced Kata", 4, "Challenging workout; great corrections on stances.", "2026-10-15"));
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

