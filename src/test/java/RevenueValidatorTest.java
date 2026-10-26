import com.cakwei.self.defence.academy.ms.RevenueReport;
import com.cakwei.self.defence.academy.ms.utils.RevenueValidator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class RevenueValidatorTest {

    @TempDir
    Path tempDir;

    @Test
    public void testValidText() {
        assertNull(RevenueValidator.validateText("Student name", "Leo Tan"));
    }

    @Test
    public void testNullOrBlankRejected() {
        assertNotNull(RevenueValidator.validateText("Student name", null));
        assertNotNull(RevenueValidator.validateText("Student name", ""));
        assertNotNull(RevenueValidator.validateText("Student name", "   "));
    }

    @Test
    public void testCommaRejected() {
        String error = RevenueValidator.validateText("Class name", "Judo, Advanced");
        assertNotNull(error);
        assertTrue(error.contains("Class name"));
        assertTrue(error.contains("comma"));
    }

    @Test
    public void testLineBreaksRejected() {
        assertNotNull(RevenueValidator.validateText("Student name", "Leo\nTan"));
        assertNotNull(RevenueValidator.validateText("Student name", "Leo\rTan"));
    }

    @Test
    public void testValidateRecordReportsFirstError() {
        assertNull(RevenueValidator.validateRecord("REG-1", "Leo", "Judo"));
        assertTrue(RevenueValidator.validateRecord("REG,1", "Leo", "Judo").contains("Registration ID"));
        assertTrue(RevenueValidator.validateRecord("REG-1", "Le,o", "Judo").contains("Student name"));
        assertTrue(RevenueValidator.validateRecord("REG-1", "Leo", "Ju,do").contains("Class name"));
    }

    @Test
    public void testSaveRecordRejectsCommaAndLeavesFileUntouched() throws IOException {
        Path db = tempDir.resolve("Revenue.txt");
        RevenueReport report = new RevenueReport(2026, null, db);
        report.saveRecord(new RevenueReport("REG-01", "Leo", "Judo", 100.0, "2026-10-01"));
        String before = Files.readString(db);

        assertThrows(IllegalArgumentException.class, () ->
                report.saveRecord(new RevenueReport("REG-02", "Doe, John", "Judo", 100.0, "2026-10-02")));

        assertEquals(before, Files.readString(db));
        assertEquals(1, report.loadAllRecords().size());
    }

    @Test
    public void testUpdateRecordRejectsComma() throws IOException {
        Path db = tempDir.resolve("Revenue.txt");
        RevenueReport report = new RevenueReport(2026, null, db);
        report.saveRecord(new RevenueReport("REG-01", "Leo", "Judo", 100.0, "2026-10-01"));
        String before = Files.readString(db);

        assertThrows(IllegalArgumentException.class, () ->
                report.updateRecord(new RevenueReport("REG-01", "Leo", "Judo, Advanced", 100.0, "2026-10-01")));

        assertEquals(before, Files.readString(db));
    }
}

