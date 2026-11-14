package com.cakwei.self.defence.academy.ms.utils;

import com.cakwei.self.defence.academy.ms.managers.BookingManager;
import com.cakwei.self.defence.academy.ms.managers.ClassManager;
import com.cakwei.self.defence.academy.ms.managers.PaymentManager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

/**
 * Ensures all 8 database text files exist on application startup,
 * automatically seeding default records if any file was deleted or is empty.
 */
public final class DatabaseSeeder {

    public static final Path DEFAULT_DB_DIR = Path.of("src/main/java/com/cakwei/self/defence/academy/ms/db");

    private DatabaseSeeder() {
    }

    /**
     * Checks all 8 database files in the default db directory and seeds any missing or empty file.
     */
    public static void seedAllIfMissing() {
        seedAllIfMissing(DEFAULT_DB_DIR);
    }

    /**
     * Checks all 8 database files in {@code dbDir} and seeds any missing or empty file.
     */
    public static void seedAllIfMissing(Path dbDir) {
        if (dbDir == null) {
            return;
        }
        try {
            if (!Files.exists(dbDir)) {
                Files.createDirectories(dbDir);
            }
        } catch (IOException e) {
            System.err.println("Failed to create database directory: " + e.getMessage());
            return;
        }

        // Managers with built-in initDefault* seeding
        BookingManager bookingManager = new BookingManager(dbDir.resolve("Bookings.txt"));
        new ClassManager(dbDir.resolve("Classes.txt"));
        new PaymentManager(dbDir.resolve("Payments.txt"), bookingManager);

        // Files seeded directly with latest snapshot when missing/empty
        seedIfMissing(dbDir.resolve("Ratings.txt"), defaultRatingsLines());
        seedIfMissing(dbDir.resolve("Users.txt"), defaultUsersLines());
        seedIfMissing(dbDir.resolve("Revenue.txt"), defaultRevenueLines());
        seedIfMissing(dbDir.resolve("Equipment.txt"), defaultEquipmentLines());
        seedIfMissing(dbDir.resolve("FacilityIssues.txt"), defaultFacilityIssueLines());
    }

    private static void seedIfMissing(Path filePath, List<String> lines) {
        try {
            if (!Files.exists(filePath) || Files.size(filePath) == 0) {
                if (filePath.getParent() != null && !Files.exists(filePath.getParent())) {
                    Files.createDirectories(filePath.getParent());
                }
                String content = String.join(System.lineSeparator(), lines) + System.lineSeparator();
                Files.writeString(filePath, content, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            }
        } catch (IOException e) {
            System.err.println("Failed to seed " + filePath.getFileName() + ": " + e.getMessage());
        }
    }

    private static List<String> defaultRatingsLines() {
        return List.of(
                "ratingId,studentUsername,instructorName,className,score,feedback,ratingDate,bookingId",
                "RAT-1001,AlexM,ProfJane,Judo Fundamentals,5,Excellent technique and very patient!,2026-10-06,BKG-1001",
                "RAT-1002,LiamK,DrAlan,Karate Advanced Kata,4,Challenging workout; great corrections on stances.,2026-10-15,",
                "RAT-1003,EthanW,ProfJane,Judo Fundamentals,2,Hurt me,2026-11-14,BKG-1004"
        );
    }

    private static List<String> defaultUsersLines() {
        return List.of(
                "userId,username,email,passwordHash,role,createdAt",
                "42223ed9-22ce-4cf5-a65d-d4f75105a346,Cakwei,charlee@cakwei.dev,$2a$12$BGjL08OhLcaaL5PYWtfhRuM6oaxUv5qI9szOyZMdm0gZuMeFIZ5ES,MANAGER,2026-10-21 14:34:05",
                "a3b8d147-19cb-4c3d-82d8-e146ef9211c4,AlexM,alex.mercer@example.com,$2a$12$NIFgmUm4Rz44jijWD9n5qei4RKfo95t6UGOvJiA4yQIarBxwo0/H.,STUDENT,2026-10-21 15:10:22",
                "f7c32e81-54a2-4b6f-bc31-291d30f402e1,ProfJane,jane.smith@university.edu,$2a$12$pkWciJ9Pven.Lf72f5ua/OtkRK7GJF3zS7ju5wGC87sdA2k0vmcmq,INSTRUCTOR,2026-10-21 15:45:00",
                "b904123a-d671-46bb-9f12-70df5c8fca39,LiamK,liam.k@cakwei.dev,$2a$12$0.jlikyJTKq.bbwQVw9YJuFZLK4T7HgNB/hQCAFuedbNVoSZVoyVO,STUDENT,2026-10-21 16:20:11",
                "cd218f09-881e-42c2-aa7a-39b1284d85fe,SophiaV,sophia.varga@example.com,$2a$12$vf8aczCJkU/VIlzGCdluPeEshKrCMoxCFnGIBX43Oifsz9TJUwppm,STUDENT,2026-10-21 17:05:54",
                "58e72c11-ef2b-4190-ac92-b43e8d12ef32,DrAlan,alan.turing@university.edu,$2a$12$u0.7TrG5rWRwzPkmLH53eeJU1ZAz6nIjiVw/hVmfQTCD95QpvQoV6,INSTRUCTOR,2026-10-22 09:15:30",
                "14a9c847-f58c-4b53-ae11-739cda81ef44,ElenaR,elena.rodriguez@example.com,$2a$12$X8sINSemL6Nd.s.mKtFg9O2Q8RBspMgmBiouZHFER5/zdzSJO.YQu,STUDENT,2026-10-22 10:02:45",
                "e8b12f45-3cc2-4411-bd88-9d214af12bc3,MarcusA,marcus.aurelius@cakwei.dev,$2a$12$dtfp0KXTp4DJL0z8aE39Suv/EW2/1qK7vrFQpALo0Ad4mLje4DwVq,ADMIN,2026-10-22 11:40:19",
                "63d719fa-fa4e-412e-9bb4-b771e843fa21,ChloeT,chloe.tan@example.com,$2a$12$9yIGodLqGZqjObj11t8gBO.rmFaSYBvNFRs2Uz0YsLqZMM2E8.Np.,STUDENT,2026-10-22 13:12:05",
                "29c418fb-79d3-4691-817c-0a2b4cd98fd2,EthanW,ethan.wong@university.edu,$2a$12$T3MMv9AmF4PJRS.roIm3GuaXitVcsAt0tRQlXvM4TaoG3WrZJ5uNC,STUDENT,2026-10-22 14:55:00",
                "f51bce50-1197-41a9-afb2-8ea01ba591a4,CakweiAdmin,cakweiadmin@cakwei.dev,$2a$12$lQOAMcgZVgOoER7jQyol0.RMOdl5DsBZCVbqT0OlY.32PdS.20.5i,ADMIN,2026-10-24 14:09:47",
                "021b3fc6-4a5e-46ad-9566-695e095ff02f,VARELLAdmin,varelladmin@admin.academy.com,$2a$12$IQrerRPJSSw4FWYnj.1mJeW.C2kT0d9aSzIC96NDx8NePItgq4YMq,STUDENT,2026-11-03 13:16:59",
                "8c41a2b0-9f12-4d8e-b310-7a9d5e21c001,OfficerBob,bob.facilities@academy.com,$2a$12$M2.x38t0R0pnngWFPoq09e7gJ7O3U.4TvAYZLoTqgEyvKJgDKyQ/2,FACILITIES_OFFICER,2026-11-11 10:00:00",
                "9d52b3c1-0a23-4e9f-c421-8b0e6f32d002,AttendSam,sam.attendance@academy.com,$2a$12$NBRWn5CUxvkNKuApb1EqD.fhBRcf3hOmRD3bp67QApcbnVZDksrZW,ATTENDANCE_OFFICER,2026-11-11 10:05:00"
        );
    }

    private static List<String> defaultRevenueLines() {
        return List.of(
                "registrationId,studentName,className,fee,date",
                "REG-1001,Alex Mercer,Judo Fundamentals,120.00,2026-10-05",
                "REG-1002,Liam King,Karate Advanced,150.00,2026-10-12",
                "REG-1003,Sophia Varga,Taekwondo Sparring,140.00,2026-10-18",
                "REG-1004,Elena Rodriguez,Krav Maga Defense,180.00,2026-09-15",
                "REG-1005,Chloe Tan,Brazilian Jiu-Jitsu,160.00,2026-09-22",
                "REG-1006,Ethan Wong,Boxing Basics,110.00,2025-11-10",
                "BKG-1004,EthanW,Judo Fundamentals,120.00,2026-11-05"
        );
    }

    private static List<String> defaultEquipmentLines() {
        return List.of(
                "EQ001,Training Mat,Mats,30,Good,2026-10-15",
                "EQ002,Heavy Punching Bag,Bags,8,Good,2026-10-20",
                "EQ003,Boxing Gloves 12oz,Gloves,4,Fair,2026-11-01",
                "EQ004,Karate Gi (Size M),Uniforms,15,Good,2026-11-02",
                "EQ005,Head Guard,Protective Gear,0,Good,2026-11-05",
                "EQ006,Focus Mitts,Gloves,10,Damaged,2026-11-06"
        );
    }

    private static List<String> defaultFacilityIssueLines() {
        return List.of(
                "FI001,INS001,Training Room A,Two mats torn near the corner,2026-11-03,Pending,",
                "FI002,INS002,Studio 2,Ceiling light flickering,2026-11-05,In Progress,Electrician booked for 12 Nov",
                "FI003,INS001,Main Hall,Air-conditioning not cooling,2026-11-07,Pending,",
                "FI004,INS003,Changing Room,Broken locker door,2026-10-28,Resolved,Hinge replaced",
                "FI005,ProfJane,Mat Zone B,Wall padding coming loose,2026-11-09,Pending,"
        );
    }
}
