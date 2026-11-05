import com.cakwei.self.defence.academy.ms.ClassSchedule;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ClassScheduleTest {

    @Test
    public void testCsvSerializationAndParsing() {
        ClassSchedule cs = new ClassSchedule("CLS-1001", "Judo Fundamentals", "Judo", "ProfJane",
                "2026-11-15", "10:00 - 11:30", 120.00, 20, "AVAILABLE");

        String csv = cs.toCsvLine();
        assertNotNull(csv);
        assertTrue(csv.contains("CLS-1001"));
        assertTrue(csv.contains("120.00"));

        ClassSchedule parsed = ClassSchedule.fromCsvLine(csv);
        assertNotNull(parsed);
        assertEquals("CLS-1001", parsed.getClassId());
        assertEquals("Judo Fundamentals", parsed.getClassName());
        assertEquals("Judo", parsed.getDiscipline());
        assertEquals("ProfJane", parsed.getInstructorName());
        assertEquals("2026-11-15", parsed.getScheduleDate());
        assertEquals("10:00 - 11:30", parsed.getScheduleTime());
        assertEquals(120.00, parsed.getFee());
        assertEquals(20, parsed.getCapacity());
        assertEquals("AVAILABLE", parsed.getStatus());
    }

    @Test
    public void testFromCsvLineInvalidReturnsNull() {
        assertNull(ClassSchedule.fromCsvLine(null));
        assertNull(ClassSchedule.fromCsvLine(""));
        assertNull(ClassSchedule.fromCsvLine("CLS-1,Judo"));
        assertNull(ClassSchedule.fromCsvLine("CLS-1,Judo,Judo,Prof,2026-11-15,10:00,NOT_A_FEE,20,AVAILABLE"));
    }
}

