import com.cakwei.self.defence.academy.ms.Equipment;
import com.cakwei.self.defence.academy.ms.Report;
import com.cakwei.self.defence.academy.ms.StockReport;
import com.cakwei.self.defence.academy.ms.managers.EquipmentManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class StockReportTest {

    @TempDir
    Path tempDir;

    @Test
    void testStockReportExtendsReportAndAggregatesFromManager() {
        EquipmentManager manager = new EquipmentManager(tempDir.resolve("Equipment.txt").toString());
        manager.add("Tatami Mats", "Mats", 12, "Good");
        manager.add("Focus Mitts", "Gloves", 3, "Fair");
        manager.add("Headgear", "Protective Gear", 0, "Damaged");

        StockReport report = new StockReport(manager);
        assertTrue(report instanceof Report);
        report.generate();

        assertEquals("Equipment Inventory Stock Report", report.getReportTitle());
        assertEquals(6, report.getColumnNames().length);
        assertEquals(3, report.getTotalItemTypes());
        assertEquals(15, report.getTotalUnits());
        assertEquals(1, report.countByStatus(StockReport.IN_STOCK));
        assertEquals(1, report.countByStatus(StockReport.LOW_STOCK));
        assertEquals(1, report.countByStatus(StockReport.OUT_OF_STOCK));

        Object[][] rows = report.getTableData();
        assertEquals(3, rows.length);
        assertEquals(StockReport.IN_STOCK, rows[0][5]);
        assertEquals(StockReport.LOW_STOCK, rows[1][5]);
        assertEquals(StockReport.OUT_OF_STOCK, rows[2][5]);

        Map<String, int[]> byCat = report.getCategorySummary();
        assertEquals(3, byCat.size());
        assertArrayEquals(new int[]{1, 12}, byCat.get("Mats"));

        report.setKeywordFilter("Mitts");
        report.generate();
        assertEquals(1, report.getTotalItemTypes());
        assertTrue(report.getSummaryText().contains("Filter: \"Mitts\""));
    }

    @Test
    void testStockStatusThresholds() {
        assertEquals(StockReport.OUT_OF_STOCK, StockReport.stockStatus(0));
        assertEquals(StockReport.LOW_STOCK, StockReport.stockStatus(1));
        assertEquals(StockReport.LOW_STOCK, StockReport.stockStatus(StockReport.LOW_STOCK_THRESHOLD - 1));
        assertEquals(StockReport.IN_STOCK, StockReport.stockStatus(StockReport.LOW_STOCK_THRESHOLD));

        StockReport listReport = new StockReport(List.of(
                new Equipment("EQ001", "Belt", "Uniforms", 5, "Good", "2026-11-01")
        ));
        listReport.generate();
        assertEquals(1, listReport.countByStatus(StockReport.IN_STOCK));
    }
}
