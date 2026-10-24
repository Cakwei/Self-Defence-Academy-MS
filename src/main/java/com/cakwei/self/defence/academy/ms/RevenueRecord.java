package com.cakwei.self.defence.academy.ms;

// Class registration revenue transaction
public class RevenueRecord {
    private String registrationId;
    private String studentName;
    private String className;
    private double fee;
    private String date; // Format: YYYY-MM-DD

    public RevenueRecord() {
    }

    public RevenueRecord(String registrationId, String studentName, String className, double fee, String date) {
        this.registrationId = registrationId;
        this.studentName = studentName;
        this.className = className;
        this.fee = fee;
        this.date = date;
    }

    public String getRegistrationId() {
        return registrationId;
    }

    public void setRegistrationId(String registrationId) {
        this.registrationId = registrationId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public double getFee() {
        return fee;
    }

    public void setFee(double fee) {
        this.fee = fee;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }
}

