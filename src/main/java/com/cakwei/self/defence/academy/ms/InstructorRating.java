package com.cakwei.self.defence.academy.ms;

public class InstructorRating {
    private String ratingId;
    private String studentUsername;
    private String instructorName;
    private String className;
    private int score; // 1 to 5
    private String feedback;
    private String ratingDate; // YYYY-MM-DD
    private String bookingId = "";

    public InstructorRating() {
    }

    public InstructorRating(String ratingId, String studentUsername, String instructorName,
                            String className, int score, String feedback, String ratingDate) {
        this(ratingId, studentUsername, instructorName, className, score, feedback, ratingDate, "");
    }

    public InstructorRating(String ratingId, String studentUsername, String instructorName,
                            String className, int score, String feedback, String ratingDate, String bookingId) {
        this.ratingId = ratingId;
        this.studentUsername = studentUsername;
        this.instructorName = instructorName;
        this.className = className;
        this.score = score;
        this.feedback = (feedback != null) ? feedback.replace(",", ";").replace("\n", " ").trim() : "";
        this.ratingDate = ratingDate;
        this.bookingId = (bookingId != null) ? bookingId.trim() : "";
    }

    public String getRatingId() {
        return ratingId;
    }

    public void setRatingId(String ratingId) {
        this.ratingId = ratingId;
    }

    public String getStudentUsername() {
        return studentUsername;
    }

    public void setStudentUsername(String studentUsername) {
        this.studentUsername = studentUsername;
    }

    public String getInstructorName() {
        return instructorName;
    }

    public void setInstructorName(String instructorName) {
        this.instructorName = instructorName;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public String getFeedback() {
        return feedback;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }

    public String getRatingDate() {
        return ratingDate;
    }

    public void setRatingDate(String ratingDate) {
        this.ratingDate = ratingDate;
    }

    public String getBookingId() {
        return bookingId;
    }

    public void setBookingId(String bookingId) {
        this.bookingId = (bookingId != null) ? bookingId.trim() : "";
    }

    public String toCsvLine() {
        String cleanFeedback = (feedback != null) ? feedback.replace(",", ";").replace("\n", " ") : "";
        String cleanBookingId = (bookingId != null) ? bookingId.trim() : "";
        return String.format("%s,%s,%s,%s,%d,%s,%s,%s%n",
                ratingId, studentUsername, instructorName, className, score, cleanFeedback, ratingDate, cleanBookingId);
    }

    public static InstructorRating fromCsvLine(String line) {
        if (line == null || line.isBlank()) {
            return null;
        }
        String[] parts = line.split(",");
        if (parts.length < 7) {
            return null;
        }
        try {
            int scoreVal = Integer.parseInt(parts[4].trim());
            String bId = (parts.length >= 8) ? parts[7].trim() : "";
            return new InstructorRating(
                    parts[0].trim(),
                    parts[1].trim(),
                    parts[2].trim(),
                    parts[3].trim(),
                    scoreVal,
                    parts[5].trim(),
                    parts[6].trim(),
                    bId
            );
        } catch (NumberFormatException e) {
            return null;
        }
    }
}

