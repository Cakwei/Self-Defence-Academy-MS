package com.cakwei.self.defence.academy.ms;

import com.cakwei.self.defence.academy.ms.managers.EquipmentManager;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Equipment Inventory Stock Report extending {@link Report}.
 * Provides stock-level classification, per-category rollups, and tabular output.
 */
public class StockReport extends Report {

    public static final int LOW_STOCK_THRESHOLD = 5;
    public static final String OUT_OF_STOCK = "Out of Stock";
    public static final String LOW_STOCK = "Low Stock";
    public static final String IN_STOCK = "In Stock";

    private static final String[] COLUMN_NAMES = {
        "ID", "Name", "Category", "Quantity", "Condition", "Stock Status"
    };

    private final EquipmentManager equipmentManager;
    private List<Equipment> items;
    private String keywordFilter;

    public StockReport() {
        this(new EquipmentManager());
    }

    public StockReport(EquipmentManager equipmentManager) {
        super("Equipment Inventory Stock Report");
        this.equipmentManager = equipmentManager;
        this.items = new ArrayList<>();
        this.keywordFilter = "";
    }

    public StockReport(List<Equipment> items) {
        super("Equipment Inventory Stock Report");
        this.equipmentManager = null;
        this.items = items == null ? new ArrayList<>() : new ArrayList<>(items);
        this.keywordFilter = "";
    }

    public void setKeywordFilter(String keywordFilter) {
        this.keywordFilter = keywordFilter == null ? "" : keywordFilter.trim();
    }

    public String getKeywordFilter() {
        return keywordFilter;
    }

    @Override
    public void generate() {
        if (equipmentManager != null) {
            this.items = new ArrayList<>(equipmentManager.search(keywordFilter));
        }
    }

    @Override
    public String[] getColumnNames() {
        return COLUMN_NAMES.clone();
    }

    @Override
    public Object[][] getTableData() {
        Object[][] rows = new Object[items.size()][COLUMN_NAMES.length];
        for (int i = 0; i < items.size(); i++) {
            Equipment eq = items.get(i);
            rows[i][0] = eq.getId();
            rows[i][1] = eq.getName();
            rows[i][2] = eq.getCategory();
            rows[i][3] = eq.getQuantity();
            rows[i][4] = eq.getCondition();
            rows[i][5] = stockStatus(eq.getQuantity());
        }
        return rows;
    }

    @Override
    public String getSummaryText() {
        String filterText = (keywordFilter == null || keywordFilter.isEmpty())
                ? "All Equipment"
                : "Filter: \"" + keywordFilter + "\"";
        return "Item Types: " + getTotalItemTypes()
                + " | Total Units: " + getTotalUnits()
                + " | Low Stock: " + countByStatus(LOW_STOCK)
                + " | Out of Stock: " + countByStatus(OUT_OF_STOCK)
                + " (" + filterText + ")";
    }

    public List<Equipment> getItems() {
        return new ArrayList<>(items);
    }

    public static String stockStatus(int quantity) {
        if (quantity <= 0) {
            return OUT_OF_STOCK;
        }
        if (quantity < LOW_STOCK_THRESHOLD) {
            return LOW_STOCK;
        }
        return IN_STOCK;
    }

    public int getTotalItemTypes() {
        return items.size();
    }

    public int getTotalUnits() {
        int total = 0;
        for (Equipment e : items) {
            total += e.getQuantity();
        }
        return total;
    }

    public int countByStatus(String status) {
        int count = 0;
        for (Equipment e : items) {
            if (stockStatus(e.getQuantity()).equals(status)) {
                count++;
            }
        }
        return count;
    }

    /** Category -> {number of item types, total units}, sorted by category name. */
    public Map<String, int[]> getCategorySummary() {
        Map<String, int[]> summary = new TreeMap<>();
        for (Equipment e : items) {
            int[] totals = summary.computeIfAbsent(e.getCategory(), k -> new int[2]);
            totals[0]++;
            totals[1] += e.getQuantity();
        }
        return summary;
    }
}
