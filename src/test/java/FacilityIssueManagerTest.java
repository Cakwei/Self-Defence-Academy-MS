import com.cakwei.self.defence.academy.ms.FacilityIssue;
import com.cakwei.self.defence.academy.ms.managers.FacilityIssueManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class FacilityIssueManagerTest {

    @TempDir
    Path tempDir;

    private FacilityIssueManager manager;

    @BeforeEach
    void setUp() {
        Path dbFile = tempDir.resolve("FacilityIssues.txt");
        manager = new FacilityIssueManager(dbFile.toString());
    }

    @Test
    void testReportAndSearchByReporter() {
        FacilityIssue f1 = manager.reportIssue("ProfJane", "Main Hall", "Broken mirror panel");
        FacilityIssue f2 = manager.reportIssue("DrAlan", "Studio 2", "Loose mat edge");

        assertEquals("FI001", f1.getId());
        assertEquals(FacilityIssue.PENDING, f1.getStatus());
        assertEquals(2, manager.getAll().size());

        List<FacilityIssue> janeIssues = manager.searchByReporter("ProfJane", "", FacilityIssueManager.ALL_STATUSES);
        assertEquals(1, janeIssues.size());
        assertEquals("FI001", janeIssues.get(0).getId());
        assertEquals("FI002", f2.getId());
    }

    @Test
    void testInstructorUpdateAndDelete() {
        FacilityIssue created = manager.reportIssue("ProfJane", "Room A", "Flickering lamp");
        manager.updateByInstructor(created.getId(), "Room B", "LED tube dead");

        FacilityIssue updated = manager.findById(created.getId());
        assertNotNull(updated);
        assertEquals("Room B", updated.getLocation());
        assertEquals("LED tube dead", updated.getDescription());

        manager.delete(created.getId());
        assertNull(manager.findById(created.getId()));
        assertThrows(IllegalArgumentException.class, () -> manager.delete("FI999"));
    }

    @Test
    void testOfficerUpdateStatusAndResolvedValidation() {
        FacilityIssue created = manager.reportIssue("ProfJane", "Dojo Floor", "Water leak near AC");

        assertThrows(IllegalArgumentException.class,
                () -> manager.updateIssue(created.getId(), FacilityIssue.RESOLVED, "   "));

        manager.updateIssue(created.getId(), FacilityIssue.IN_PROGRESS, "Technician scheduled");
        assertEquals(FacilityIssue.IN_PROGRESS, manager.findById(created.getId()).getStatus());

        manager.updateIssue(created.getId(), FacilityIssue.RESOLVED, "Drain pipe cleared");
        FacilityIssue resolved = manager.findById(created.getId());
        assertEquals(FacilityIssue.RESOLVED, resolved.getStatus());
        assertEquals("Drain pipe cleared", resolved.getRemarks());
    }
}
