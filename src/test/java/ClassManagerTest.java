import com.cakwei.self.defence.academy.ms.ClassSchedule;
import com.cakwei.self.defence.academy.ms.managers.ClassManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ClassManagerTest {

    @TempDir
    Path tempDir;

    private ClassManager classManager;
    private Path tempDb;

    @BeforeEach
    public void setUp() {
        tempDb = tempDir.resolve("ClassesTest.txt");
        classManager = new ClassManager(tempDb);
    }

    @Test
    public void testAutoSeedsInitialClasses() throws IOException {
        List<ClassSchedule> classes = classManager.getAllClasses();
        assertFalse(classes.isEmpty(), "Should seed initial classes if file empty");
        assertTrue(classes.size() >= 6);

        ClassSchedule first = classes.get(0);
        assertNotNull(first.getClassId());
        assertNotNull(first.getClassName());
        assertEquals("AVAILABLE", first.getStatus());
    }

    @Test
    public void testGetClassById() throws IOException {
        ClassSchedule cs = classManager.getClassById("CLS-1001");
        assertNotNull(cs);
        assertEquals("Judo Fundamentals", cs.getClassName());

        assertNull(classManager.getClassById("NON_EXISTENT"));
        assertNull(classManager.getClassById(null));
    }

    @Test
    public void testSearchClasses() throws IOException {
        List<ClassSchedule> results = classManager.searchClasses("Judo");
        assertFalse(results.isEmpty());
        assertTrue(results.get(0).getClassName().contains("Judo"));

        List<ClassSchedule> instructorResults = classManager.searchClasses("ProfJane");
        assertFalse(instructorResults.isEmpty());

        List<ClassSchedule> emptySearch = classManager.searchClasses("");
        assertEquals(classManager.getAllClasses().size(), emptySearch.size());
    }

    @Test
    public void testSaveAndGetAvailableClasses() throws IOException {
        ClassSchedule cs = new ClassSchedule("CLS-9999", "Special BJJ", "BJJ", "ProfJane",
                "2026-12-01", "18:00 - 19:30", 160.0, 10, "AVAILABLE");
        classManager.saveClass(cs);

        ClassSchedule retrieved = classManager.getClassById("CLS-9999");
        assertNotNull(retrieved);
        assertEquals("Special BJJ", retrieved.getClassName());

        // Update status to FULL
        retrieved.setStatus("FULL");
        boolean updated = classManager.updateClass(retrieved);
        assertTrue(updated);

        List<ClassSchedule> available = classManager.getAvailableClasses();
        boolean containsFull = available.stream().anyMatch(c -> "CLS-9999".equals(c.getClassId()));
        assertFalse(containsFull, "FULL class should not be in available classes list");
    }

    @Test
    public void testExpirePastClasses() throws IOException {
        String pastDate = java.time.LocalDate.now().minusDays(3).toString();
        String futureDate = java.time.LocalDate.now().plusDays(10).toString();

        classManager.saveClass(new ClassSchedule("CLS-PAST1", "Past Class", "Judo", "ProfJane",
                pastDate, "10:00 - 11:30", 120.0, 10, "AVAILABLE"));
        classManager.saveClass(new ClassSchedule("CLS-FUT1", "Future Class", "Judo", "ProfJane",
                futureDate, "10:00 - 11:30", 120.0, 10, "AVAILABLE"));

        int expired = classManager.expirePastClasses();
        assertTrue(expired >= 1);
        assertEquals("EXPIRED", classManager.getClassById("CLS-PAST1").getStatus());
        assertEquals("AVAILABLE", classManager.getClassById("CLS-FUT1").getStatus());
    }
}

