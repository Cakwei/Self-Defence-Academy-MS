import com.cakwei.self.defence.academy.ms.utils.CsvExportUtil;
import com.cakwei.self.defence.academy.ms.utils.ReceiptHelper;
import org.junit.jupiter.api.Test;

import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import static org.junit.jupiter.api.Assertions.*;

public class ExportAndReceiptUtilTest {

    @Test
    void escapeCsv_handlesCommasQuotesAndNulls() {
        assertEquals("", CsvExportUtil.escapeCsv(null));
        assertEquals("plain", CsvExportUtil.escapeCsv("plain"));
        assertEquals("\"hello, world\"", CsvExportUtil.escapeCsv("hello, world"));
        assertEquals("\"say \"\"hi\"\"\"", CsvExportUtil.escapeCsv("say \"hi\""));
    }

    @Test
    void buildCsvFromTable_exportsHeadersAndRows() {
        DefaultTableModel model = new DefaultTableModel(new Object[]{"ID", "Name", "Notes"}, 0);
        model.addRow(new Object[]{"PAY-1", "Alex", "Paid, full"});
        model.addRow(new Object[]{"PAY-2", "Sam", null});
        JTable table = new JTable(model);

        String csv = CsvExportUtil.buildCsvFromTable(table);
        String[] lines = csv.split("\\R");
        assertEquals(3, lines.length);
        assertEquals("ID,Name,Notes", lines[0]);
        assertEquals("PAY-1,Alex,\"Paid, full\"", lines[1]);
        assertEquals("PAY-2,Sam,", lines[2]);
    }

    @Test
    void formatReceipt_containsAllFieldsAndFallbacks() {
        String receipt = ReceiptHelper.formatReceipt(
                "PAY-1001", "BKG-2001", "AlexM", "Judo Fundamentals",
                "120.00", "2026-11-14", "Card", "SUCCESS");
        assertTrue(receipt.contains("PAY-1001"));
        assertTrue(receipt.contains("BKG-2001"));
        assertTrue(receipt.contains("AlexM"));
        assertTrue(receipt.contains("Judo Fundamentals"));
        assertTrue(receipt.contains("120.00"));
        assertTrue(receipt.contains("SUCCESS"));

        String blankFallback = ReceiptHelper.formatReceipt(null, "", null, null, null, null, null, null);
        assertTrue(blankFallback.contains("Receipt / Payment ID : -"));
    }
}
