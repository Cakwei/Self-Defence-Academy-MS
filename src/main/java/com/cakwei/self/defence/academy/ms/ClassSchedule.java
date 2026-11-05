package com.cakwei.self.defence.academy.ms;

import java.util.Locale;

public class ClassSchedule {
    private String classId;
    private String className;
    private String discipline;
    private String instructorName;
    private String scheduleDate; // YYYY-MM-DD
    private String scheduleTime; // e.g., The format is "10:00 - 11:30"!!!
    private double fee;
    private int capacity;
    private String status; // AVAILABLE, FULL, CANCELLED

    public ClassSchedule() {
    }

    public ClassSchedule(String classId, String className, String discipline, String instructorName,
                         String scheduleDate, String scheduleTime, double fee, int capacity, String status) {
        this.classId = classId;
        this.className = className;
        this.discipline = discipline;
        this.instructorName = instructorName;
        this.scheduleDate = scheduleDate;
        this.scheduleTime = scheduleTime;
        this.fee = fee;
        this.capacity = capacity;
        this.status = (status != null && !status.isBlank()) ? status : "AVAILABLE";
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

    public String getDiscipline() {
        return discipline;
    }

    public void setDiscipline(String discipline) {
        this.discipline = discipline;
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

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String toCsvLine() {
        return String.format(Locale.US, "%s,%s,%s,%s,%s,%s,%.2f,%d,%s%n",
                classId, className, discipline, instructorName, scheduleDate, scheduleTime, fee, capacity, status);
    }

    public static ClassSchedule fromCsvLine(String line) {
        if (line == null || line.isBlank()) {
            return null;
        }
        String[] parts = line.split(",");
        if (parts.length < 9) {
            return null;
        }
        try {
            double feeVal = Double.parseDouble(parts[6].trim());
            int capVal = Integer.parseInt(parts[7].trim());
            return new ClassSchedule(
                    parts[0].trim(),
                    parts[1].trim(),
                    parts[2].trim(),
                    parts[3].trim(),
                    parts[4].trim(),
                    parts[5].trim(),
                    feeVal,
                    capVal,
                    parts[8].trim()
            );
        } catch (NumberFormatException e) {
            return null;
        }
    }
}

