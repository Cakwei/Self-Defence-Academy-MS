package com.cakwei.self.defence.academy.ms.managers;

import com.cakwei.self.defence.academy.ms.ClassSchedule;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class ClassManager {

    public static final Path DEFAULT_DB_PATH = Path.of("src/main/java/com/cakwei/self/defence/academy/ms/db/Classes.txt");
    private static final String CSV_HEADER = "classId,className,discipline,instructorName,scheduleDate,scheduleTime,fee,capacity,status";

    private final Path dbPath;

    public ClassManager() {
        this(DEFAULT_DB_PATH);
    }

    public ClassManager(Path dbPath) {
        this.dbPath = dbPath;
        initDefaultClasses();
    }

    public Path getDbPath() {
        return dbPath;
    }

    private void initDefaultClasses() {
        try {
            if (dbPath.getParent() != null && !Files.exists(dbPath.getParent())) {
                Files.createDirectories(dbPath.getParent());
            }
            if (!Files.exists(dbPath) || Files.size(dbPath) == 0) {
                List<ClassSchedule> seeds = new ArrayList<>();
                seeds.add(new ClassSchedule("CLS-1001", "Judo Fundamentals", "Judo", "ProfJane", "2027-01-10", "10:00 - 11:30", 120.00, 20, "AVAILABLE"));
                seeds.add(new ClassSchedule("CLS-1002", "Karate Advanced Kata", "Karate", "DrAlan", "2027-01-12", "14:00 - 15:30", 150.00, 15, "AVAILABLE"));
                seeds.add(new ClassSchedule("CLS-1003", "Taekwondo Sparring", "Taekwondo", "ProfJane", "2027-01-15", "09:00 - 10:30", 140.00, 18, "AVAILABLE"));
                seeds.add(new ClassSchedule("CLS-1004", "MMA Ground & Pound", "MMA", "DrAlan", "2027-01-18", "16:00 - 17:30", 180.00, 12, "AVAILABLE"));
                seeds.add(new ClassSchedule("CLS-1005", "Boxing Basics & Footwork", "Boxing", "ProfJane", "2027-01-20", "11:00 - 12:30", 110.00, 25, "AVAILABLE"));
                seeds.add(new ClassSchedule("CLS-1006", "Self-Defence Street Awareness", "Self-Defence", "DrAlan", "2026-11-10", "15:00 - 16:30", 130.00, 20, "EXPIRED"));
                seeds.add(new ClassSchedule("CLS-1007", "Muay Thai Conditioning", "Muay Thai", "ProfJane", "2026-11-12", "18:00 - 19:30", 135.00, 16, "EXPIRED"));
                seeds.add(new ClassSchedule("CLS-1008", "BJJ Guard Retention", "BJJ", "DrAlan", "2026-11-15", "10:00 - 11:30", 160.00, 14, "EXPIRED"));
                seeds.add(new ClassSchedule("CLS-1009", "Krav Maga Essentials", "Krav Maga", "ProfJane", "2026-11-18", "14:00 - 15:30", 145.00, 18, "EXPIRED"));
                saveAllClasses(seeds);
            }
        } catch (IOException e) {
            System.err.println("Failed to seed initial classes: " + e.getMessage());
        }
    }

    public List<ClassSchedule> getAllClasses() throws IOException {
        List<ClassSchedule> classes = new ArrayList<>();
        if (!Files.exists(dbPath)) {
            return classes;
        }

        List<String> lines = Files.readAllLines(dbPath);
        for (String line : lines) {
            if (line.isBlank() || line.startsWith("classId,")) {
                continue;
            }
            ClassSchedule cs = ClassSchedule.fromCsvLine(line);
            if (cs != null) {
                classes.add(cs);
            }
        }
        return classes;
    }

    public List<ClassSchedule> getAvailableClasses() throws IOException {
        List<ClassSchedule> available = new ArrayList<>();
        for (ClassSchedule cs : getAllClasses()) {
            if ("AVAILABLE".equalsIgnoreCase(cs.getStatus())) {
                available.add(cs);
            }
        }
        return available;
    }

    public ClassSchedule getClassById(String classId) throws IOException {
        if (classId == null || classId.isBlank()) {
            return null;
        }
        for (ClassSchedule cs : getAllClasses()) {
            if (cs.getClassId().equalsIgnoreCase(classId.trim())) {
                return cs;
            }
        }
        return null;
    }

    public List<ClassSchedule> searchClasses(String query) throws IOException {
        List<ClassSchedule> all = getAllClasses();
        if (query == null || query.isBlank()) {
            return all;
        }
        String q = query.trim().toLowerCase();
        List<ClassSchedule> results = new ArrayList<>();
        for (ClassSchedule cs : all) {
            if (cs.getClassName().toLowerCase().contains(q)
                    || cs.getDiscipline().toLowerCase().contains(q)
                    || cs.getInstructorName().toLowerCase().contains(q)
                    || cs.getScheduleDate().toLowerCase().contains(q)) {
                results.add(cs);
            }
        }
        return results;
    }

    public void saveClass(ClassSchedule cs) throws IOException {
        if (cs == null) {
            throw new IllegalArgumentException("Class schedule cannot be null.");
        }
        if (dbPath.getParent() != null && !Files.exists(dbPath.getParent())) {
            Files.createDirectories(dbPath.getParent());
        }
        if (!Files.exists(dbPath)) {
            Files.writeString(dbPath, CSV_HEADER + System.lineSeparator(), StandardOpenOption.CREATE);
        }
        Files.writeString(dbPath, cs.toCsvLine(), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    public boolean updateClass(ClassSchedule updatedClass) throws IOException {
        if (updatedClass == null || updatedClass.getClassId() == null) {
            return false;
        }
        List<ClassSchedule> list = getAllClasses();
        boolean found = false;
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getClassId().equalsIgnoreCase(updatedClass.getClassId())) {
                list.set(i, updatedClass);
                found = true;
                break;
            }
        }
        if (found) {
            saveAllClasses(list);
        }
        return found;
    }

    public static boolean isPastClass(ClassSchedule cs) {
        if (cs == null || cs.getScheduleDate() == null || cs.getScheduleDate().isBlank()) {
            return false;
        }
        try {
            return LocalDate.parse(cs.getScheduleDate().trim()).isBefore(LocalDate.now());
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    public int expirePastClasses() throws IOException {
        List<ClassSchedule> list = getAllClasses();
        int expiredCount = 0;
        for (ClassSchedule cs : list) {
            if (("AVAILABLE".equalsIgnoreCase(cs.getStatus()) || "FULL".equalsIgnoreCase(cs.getStatus()))
                    && isPastClass(cs)) {
                cs.setStatus("EXPIRED");
                expiredCount++;
            }
        }
        if (expiredCount > 0) {
            saveAllClasses(list);
        }
        return expiredCount;
    }

    public void syncClassStatus(String classId, int enrolledCount) throws IOException {
        ClassSchedule cs = getClassById(classId);
        if (cs == null || "CANCELLED".equalsIgnoreCase(cs.getStatus()) || "EXPIRED".equalsIgnoreCase(cs.getStatus())) {
            return;
        }
        if (enrolledCount >= cs.getCapacity() && !"FULL".equalsIgnoreCase(cs.getStatus())) {
            cs.setStatus("FULL");
            updateClass(cs);
        } else if (enrolledCount < cs.getCapacity() && "FULL".equalsIgnoreCase(cs.getStatus())) {
            cs.setStatus("AVAILABLE");
            updateClass(cs);
        }
    }

    public void saveAllClasses(List<ClassSchedule> list) throws IOException {
        if (dbPath.getParent() != null && !Files.exists(dbPath.getParent())) {
            Files.createDirectories(dbPath.getParent());
        }
        StringBuilder sb = new StringBuilder(CSV_HEADER).append(System.lineSeparator());
        for (ClassSchedule cs : list) {
            sb.append(cs.toCsvLine());
        }
        Files.writeString(dbPath, sb.toString(), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }
}

