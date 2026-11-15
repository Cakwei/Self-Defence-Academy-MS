package com.cakwei.self.defence.academy.ms.utils;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * Shared utility for exporting visible JTable rows (respecting active filters/sorters) to CSV.
 */
public final class CsvExportUtil {

    private CsvExportUtil() {
    }

    public static void exportTableToCsv(Component parent, JTable table, String defaultFileName) {
        if (table == null || table.getRowCount() == 0) {
            JOptionPane.showMessageDialog(parent, "There are no rows to export.", "Export CSV", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Table to CSV");
        chooser.setFileFilter(new FileNameExtensionFilter("CSV Files (*.csv)", "csv"));
        chooser.setSelectedFile(new File(defaultFileName.endsWith(".csv") ? defaultFileName : defaultFileName + ".csv"));

        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getAbsolutePath() + ".csv");
        }

        try {
            String csvContent = buildCsvFromTable(table);
            Files.writeString(file.toPath(), csvContent, StandardCharsets.UTF_8);
            JOptionPane.showMessageDialog(parent,
                    "Exported " + table.getRowCount() + " row(s) to:\n" + file.getAbsolutePath(),
                    "Export Successful",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(parent,
                    "Failed to export CSV: " + ex.getMessage(),
                    "Export Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public static String buildCsvFromTable(JTable table) {
        StringBuilder sb = new StringBuilder();
        int colCount = table.getColumnCount();
        for (int c = 0; c < colCount; c++) {
            if (c > 0) sb.append(',');
            sb.append(escapeCsv(table.getColumnName(c)));
        }
        sb.append(System.lineSeparator());

        int rowCount = table.getRowCount();
        for (int r = 0; r < rowCount; r++) {
            for (int c = 0; c < colCount; c++) {
                if (c > 0) sb.append(',');
                Object val = table.getValueAt(r, c);
                sb.append(escapeCsv(val == null ? "" : val.toString()));
            }
            sb.append(System.lineSeparator());
        }
        return sb.toString();
    }

    public static String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        boolean needsQuotes = value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r");
        if (!needsQuotes) {
            return value;
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
