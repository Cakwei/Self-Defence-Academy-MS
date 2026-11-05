package com.cakwei.self.defence.academy.ms;

import java.util.Locale;

public class ClassBooking {
    private String bookingId;
    private String studentUsername;
    private String classId;
    private String className;
    private String instructorName;
    private String scheduleDate;
    private String scheduleTime;
    private double fee;
    private String status;           // BOOKED, RESCHEDULED, CANCELLED
    private String paymentStatus;    // UNPAID, PAID
    private String attendanceStatus; // PENDING, PRESENT, ABSENT, LATE
    private String bookingCreatedAt;

    public ClassBooking() {
    }

    public ClassBooking(String bookingId, String studentUsername, String classId, String className,
                        String instructorName, String scheduleDate, String scheduleTime, double fee,
                        String status, String paymentStatus, String attendanceStatus, String bookingCreatedAt) {
        this.bookingId = bookingId;
        this.studentUsername = studentUsername;
        this.classId = classId;
        this.className = className;
        this.instructorName = instructorName;
        this.scheduleDate = scheduleDate;
        this.scheduleTime = scheduleTime;
        this.fee = fee;
        this.status = (status != null && !status.isBlank()) ? status : "BOOKED";
        this.paymentStatus = (paymentStatus != null && !paymentStatus.isBlank()) ? paymentStatus : "UNPAID";
        this.attendanceStatus = (attendanceStatus != null && !attendanceStatus.isBlank()) ? attendanceStatus : "PENDING";
        this.bookingCreatedAt = bookingCreatedAt;
    }

    public String getBookingId() {
        return bookingId;
    }

    public void setBookingId(String bookingId) {
        this.bookingId = bookingId;
    }

    public String getStudentUsername() {
        return studentUsername;
    }

    public void setStudentUsername(String studentUsername) {
        this.studentUsername = studentUsername;
    }

    public String getClassId() {
        return classId;
    }

    public void setClassId(String classId) {
        this.classId = classId;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getInstructorName() {
        return instructorName;
    }

    public void setInstructorName(String instructorName) {
        this.instructorName = instructorName;
    }

    public String getScheduleDate() {
        return scheduleDate;
    }

    public void setScheduleDate(String scheduleDate) {
        this.scheduleDate = scheduleDate;
    }

    public String getScheduleTime() {
        return scheduleTime;
    }

    public void setScheduleTime(String scheduleTime) {
        this.scheduleTime = scheduleTime;
    }

    public double getFee() {
        return fee;
    }

    public void setFee(double fee) {
        this.fee = fee;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getAttendanceStatus() {
        return attendanceStatus;
    }

    public void setAttendanceStatus(String attendanceStatus) {
        this.attendanceStatus = attendanceStatus;
    }

    public String getBookingCreatedAt() {
        return bookingCreatedAt;
    }

    public void setBookingCreatedAt(String bookingCreatedAt) {
        this.bookingCreatedAt = bookingCreatedAt;
    }

    public String toCsvLine() {
        return String.format(Locale.US, "%s,%s,%s,%s,%s,%s,%s,%.2f,%s,%s,%s,%s%n",
                bookingId, studentUsername, classId, className, instructorName,
                scheduleDate, scheduleTime, fee, status, paymentStatus, attendanceStatus, bookingCreatedAt);
    }

    public static ClassBooking fromCsvLine(String line) {
        if (line == null || line.isBlank()) {
            return null;
        }
        String[] parts = line.split(",");
        if (parts.length < 12) {
            return null;
        }
        try {
            double feeVal = Double.parseDouble(parts[7].trim());
            return new ClassBooking(
                    parts[0].trim(),
                    parts[1].trim(),
                    parts[2].trim(),
                    parts[3].trim(),
                    parts[4].trim(),
                    parts[5].trim(),
                    parts[6].trim(),
                    feeVal,
                    parts[8].trim(),
                    parts[9].trim(),
                    parts[10].trim(),
                    parts[11].trim()
            );
        } catch (NumberFormatException e) {
            return null;
        }
    }
}

