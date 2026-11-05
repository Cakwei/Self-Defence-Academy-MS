package com.cakwei.self.defence.academy.ms;

import java.util.Locale;

public class Payment {
    private String paymentId;
    private String bookingId;
    private String studentUsername;
    private String className;
    private double amount;
    private String paymentDate; // YYYY-MM-DD
    private String paymentMethod;
    private String status;

    public Payment() {
    }

    public Payment(String paymentId, String bookingId, String studentUsername, String className,
                   double amount, String paymentDate, String paymentMethod, String status) {
        this.paymentId = paymentId;
        this.bookingId = bookingId;
        this.studentUsername = studentUsername;
        this.className = className;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.paymentMethod = paymentMethod;
        this.status = (status != null && !status.isBlank()) ? status : "SUCCESS";
    }

    public String getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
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

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(String paymentDate) {
        this.paymentDate = paymentDate;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String toCsvLine() {
        return String.format(Locale.US, "%s,%s,%s,%s,%.2f,%s,%s,%s%n",
                paymentId, bookingId, studentUsername, className, amount, paymentDate, paymentMethod, status);
    }

    public static Payment fromCsvLine(String line) {
        if (line == null || line.isBlank()) {
            return null;
        }
        String[] parts = line.split(",");
        if (parts.length < 8) {
            return null;
        }
        try {
            double amt = Double.parseDouble(parts[4].trim());
            return new Payment(
                    parts[0].trim(),
                    parts[1].trim(),
                    parts[2].trim(),
                    parts[3].trim(),
                    amt,
                    parts[5].trim(),
                    parts[6].trim(),
                    parts[7].trim()
            );
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
