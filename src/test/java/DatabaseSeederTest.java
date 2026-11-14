import com.cakwei.self.defence.academy.ms.RevenueReport;
import com.cakwei.self.defence.academy.ms.managers.BookingManager;
import com.cakwei.self.defence.academy.ms.managers.ClassManager;
import com.cakwei.self.defence.academy.ms.managers.EquipmentManager;
import com.cakwei.self.defence.academy.ms.managers.FacilityIssueManager;
import com.cakwei.self.defence.academy.ms.managers.PaymentManager;
import com.cakwei.self.defence.academy.ms.managers.RatingManager;
import com.cakwei.self.defence.academy.ms.managers.UserManager;
import com.cakwei.self.defence.academy.ms.utils.DatabaseSeeder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class DatabaseSeederTest {

    @TempDir
    Path tempDir;

    @Test
    public void testSeedsAllMissingDatabaseFiles() throws IOException {
        List<String> expectedFiles = List.of(
                "Users.txt",
                "Classes.txt",
                "Bookings.txt",
                "Payments.txt",
                "Ratings.txt",
                "Revenue.txt",
                "Equipment.txt",
                "FacilityIssues.txt"
        );

        for (String name : expectedFiles) {
            assertFalse(Files.exists(tempDir.resolve(name)));
        }

        DatabaseSeeder.seedAllIfMissing(tempDir);

        for (String name : expectedFiles) {
            Path p = tempDir.resolve(name);
            assertTrue(Files.exists(p), name + " should be created");
            assertTrue(Files.size(p) > 0, name + " should not be empty");
        }

        // Verify seeded records are readable by their managers/reports
        assertFalse(new UserManager(tempDir.resolve("Users.txt")).getAllUsers().isEmpty());
        assertFalse(new ClassManager(tempDir.resolve("Classes.txt")).getAllClasses().isEmpty());
        BookingManager bookingManager = new BookingManager(tempDir.resolve("Bookings.txt"));
        assertFalse(bookingManager.getAllBookings().isEmpty());
        assertFalse(new PaymentManager(tempDir.resolve("Payments.txt"), bookingManager).getAllPayments().isEmpty());
        assertFalse(new RatingManager(tempDir.resolve("Ratings.txt")).getAllRatings().isEmpty());
        assertFalse(new RevenueReport(tempDir.resolve("Revenue.txt")).loadAllRecords().isEmpty());
        assertFalse(new EquipmentManager(tempDir.resolve("Equipment.txt").toString()).getAll().isEmpty());
        assertFalse(new FacilityIssueManager(tempDir.resolve("FacilityIssues.txt").toString()).getAll().isEmpty());
    }

    @Test
    public void testDoesNotOverwriteExistingFile() throws IOException {
        DatabaseSeeder.seedAllIfMissing(tempDir);
        Path usersFile = tempDir.resolve("Users.txt");
        String customContent = "userId,username,email,passwordHash,role,createdAt\ncustom,test,test@example.com,hash,STUDENT,2026-01-01 00:00:00\n";
        Files.writeString(usersFile, customContent);

        DatabaseSeeder.seedAllIfMissing(tempDir);
        assertEquals(customContent, Files.readString(usersFile));
    }
}
