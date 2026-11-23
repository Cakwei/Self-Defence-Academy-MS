package com.cakwei.self.defence.academy.ms.ui;

import com.cakwei.self.defence.academy.ms.AttendanceReport;
import com.cakwei.self.defence.academy.ms.ClassBooking;
import java.awt.event.HierarchyEvent;
import java.io.IOException;
import java.util.Set;
import java.util.TreeSet;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JTable;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

/**
 * Panel for Attendance Officers to view and filter attendance summary reports.
 */
public class AttendanceReportPanel extends javax.swing.JPanel {

    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> rowSorter;
    private final AttendanceReport attendanceReportService;
    private boolean isPopulatingFilter = false;

    public AttendanceReportPanel() {
        this(new AttendanceReport());
    }

    public AttendanceReportPanel(AttendanceReport attendanceReportService) {
        this.attendanceReportService = (attendanceReportService != null) ? attendanceReportService : new AttendanceReport();
        initComponents();
        applyTheme();
        setupTable();
        setupFilters();
        loadReportData();
    }

    private void applyTheme() {
        setBackground(DojoTheme.CANVAS_BG);
        headerPanel.setBackground(DojoTheme.CANVAS_BG);
        titleLabel.setForeground(DojoTheme.TEXT_HEADLINE);
        summaryLabel.setForeground(DojoTheme.TEXT_MUTED);
        classFilterLabel.setForeground(DojoTheme.TEXT_SUB);
        statusFilterLabel.setForeground(DojoTheme.TEXT_SUB);
        searchLabel.setForeground(DojoTheme.TEXT_SUB);
        DojoTheme.styleSecondaryButton(refreshBtn);
        DojoTheme.styleSecondaryButton(exportCsvBtn);
        jScrollPane1.setBorder(javax.swing.BorderFactory.createLineBorder(DojoTheme.BORDER_COLOR, 1));
        jScrollPane1.getViewport().setBackground(DojoTheme.CARD_BG);
        searchField.putClientProperty("JTextField.placeholderText", "Search student, class, ID...");
        fromDateField.putClientProperty("JTextField.placeholderText", "From (YYYY-MM-DD)");
        toDateField.putClientProperty("JTextField.placeholderText", "To (YYYY-MM-DD)");
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        headerPanel = new javax.swing.JPanel();
        titleLabel = new javax.swing.JLabel();
        summaryLabel = new javax.swing.JLabel();
        refreshBtn = new javax.swing.JButton();
        exportCsvBtn = new javax.swing.JButton();
        fromDateField = new javax.swing.JTextField();
        toDateField = new javax.swing.JTextField();
        classFilterLabel = new javax.swing.JLabel();
        classFilterCombo = new javax.swing.JComboBox<>();
        statusFilterLabel = new javax.swing.JLabel();
        statusFilterCombo = new javax.swing.JComboBox<>();
        searchLabel = new javax.swing.JLabel();
        searchField = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        reportTable = new javax.swing.JTable();

        addHierarchyListener(this::formHierarchyChanged);

        headerPanel.setBackground(new java.awt.Color(241, 245, 249));

        titleLabel.setFont(new java.awt.Font("Helvetica Neue", 1, 32)); // NOI18N
        titleLabel.setForeground(new java.awt.Color(15, 23, 42));
        titleLabel.setText("Attendance Report");

        summaryLabel.setFont(new java.awt.Font("Helvetica Neue", 0, 15)); // NOI18N
        summaryLabel.setForeground(new java.awt.Color(100, 116, 139));
        summaryLabel.setText("Total: 0 | Attendance Rate: 0.0%");

        refreshBtn.setText("Refresh");
        refreshBtn.addActionListener(this::refreshBtnActionPerformed);

        exportCsvBtn.setText("Export CSV");
        exportCsvBtn.addActionListener(this::exportCsvBtnActionPerformed);

        classFilterLabel.setForeground(new java.awt.Color(71, 85, 105));
        classFilterLabel.setText("Class:");

        classFilterCombo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All Classes" }));

        statusFilterLabel.setForeground(new java.awt.Color(71, 85, 105));
        statusFilterLabel.setText("Attendance:");

        statusFilterCombo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All Statuses", "PRESENT", "LATE", "ABSENT", "PENDING" }));

        searchLabel.setForeground(new java.awt.Color(71, 85, 105));
        searchLabel.setText("Search:");

        javax.swing.GroupLayout headerPanelLayout = new javax.swing.GroupLayout(headerPanel);
        headerPanel.setLayout(headerPanelLayout);
        headerPanelLayout.setHorizontalGroup(
            headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(headerPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(headerPanelLayout.createSequentialGroup()
                        .addComponent(titleLabel)
                        .addGap(20, 20, 20)
                        .addComponent(summaryLabel)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(headerPanelLayout.createSequentialGroup()
                        .addComponent(refreshBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(exportCsvBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 105, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 20, Short.MAX_VALUE)
                        .addComponent(fromDateField, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(toDateField, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(classFilterLabel)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(classFilterCombo, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(statusFilterLabel)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(statusFilterCombo, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(searchLabel)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(searchField, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        headerPanelLayout.setVerticalGroup(
            headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(headerPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(titleLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(summaryLabel))
                .addGap(12, 12, 12)
                .addGroup(headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(refreshBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(exportCsvBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(fromDateField, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(toDateField, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(classFilterLabel)
                    .addComponent(classFilterCombo, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(statusFilterLabel)
                    .addComponent(statusFilterCombo, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(searchLabel)
                    .addComponent(searchField, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(15, Short.MAX_VALUE))
        );

        reportTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {
                "Booking ID", "Student", "Class Name", "Instructor", "Date", "Time", "Attendance"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(reportTable);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(headerPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(headerPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 346, Short.MAX_VALUE)
                .addContainerGap())
        );
    }// </editor-fold>//GEN-END:initComponents

    private void formHierarchyChanged(java.awt.event.HierarchyEvent evt) {//GEN-FIRST:event_formHierarchyChanged
        if ((evt.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing()) {
            loadReportData();
        }
    }//GEN-LAST:event_formHierarchyChanged

    private void refreshBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_refreshBtnActionPerformed
        loadReportData();
    }//GEN-LAST:event_refreshBtnActionPerformed

    private void exportCsvBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_exportCsvBtnActionPerformed
        com.cakwei.self.defence.academy.ms.utils.CsvExportUtil.exportTableToCsv(this, reportTable, "attendance_report.csv");
    }//GEN-LAST:event_exportCsvBtnActionPerformed

    private void setupTable() {
        DojoTheme.styleTable(reportTable);
        reportTable.setRowHeight(34);

        tableModel = new DefaultTableModel(attendanceReportService.getColumnNames(), 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        reportTable.setModel(tableModel);
        rowSorter = new TableRowSorter<>(tableModel);
        reportTable.setRowSorter(rowSorter);

        reportTable.getColumnModel().getColumn(6).setCellRenderer(new StatusBadgeRenderer());
    }

    private void setupFilters() {
        classFilterCombo.addActionListener(e -> {
            if (!isPopulatingFilter) {
                generateAndBindReport();
            }
        });
        statusFilterCombo.addActionListener(e -> generateAndBindReport());

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                generateAndBindReport();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                generateAndBindReport();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                generateAndBindReport();
            }
        });

        DocumentListener dateListener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { generateAndBindReport(); }
            @Override
            public void removeUpdate(DocumentEvent e) { generateAndBindReport(); }
            @Override
            public void changedUpdate(DocumentEvent e) { generateAndBindReport(); }
        };
        fromDateField.getDocument().addDocumentListener(dateListener);
        toDateField.getDocument().addDocumentListener(dateListener);
    }

    public void loadReportData() {
        try {
            attendanceReportService.getBookingManager().autoClosePastPendingAttendance();
        } catch (IOException ignored) {
        }
        populateClassFilter();
        generateAndBindReport();
    }

    private void populateClassFilter() {
        isPopulatingFilter = true;
        try {
            Object currentSelection = classFilterCombo.getSelectedItem();
            Set<String> classNames = new TreeSet<>();
            for (ClassBooking cb : attendanceReportService.getBookingManager().getAllBookings()) {
                if (!"CANCELLED".equalsIgnoreCase(cb.getStatus()) && cb.getClassName() != null && !cb.getClassName().isBlank()) {
                    classNames.add(cb.getClassName());
                }
            }
            DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
            model.addElement("All Classes");
            for (String c : classNames) {
                model.addElement(c);
            }
            classFilterCombo.setModel(model);
            if (currentSelection != null && classNames.contains(currentSelection.toString())) {
                classFilterCombo.setSelectedItem(currentSelection);
            }
        } catch (IOException ex) {
            // Keep default All Classes
        } finally {
            isPopulatingFilter = false;
        }
    }

    private void generateAndBindReport() {
        if (tableModel == null) return;
        tableModel.setRowCount(0);

        String classFilter = classFilterCombo.getSelectedItem() != null ? classFilterCombo.getSelectedItem().toString() : "All Classes";
        String statusFilter = statusFilterCombo.getSelectedItem() != null ? statusFilterCombo.getSelectedItem().toString() : "All Statuses";
        String query = searchField != null ? searchField.getText() : "";

        attendanceReportService.setFilters(classFilter, statusFilter, query);
        attendanceReportService.generate();

        String fromDate = fromDateField != null ? fromDateField.getText().trim() : "";
        String toDate = toDateField != null ? toDateField.getText().trim() : "";

        Object[][] rows = attendanceReportService.getTableData();
        for (Object[] row : rows) {
            String rowDate = row[4] != null ? row[4].toString().trim() : "";
            if (!fromDate.isEmpty() && !rowDate.isEmpty() && rowDate.compareTo(fromDate) < 0) {
                continue;
            }
            if (!toDate.isEmpty() && !rowDate.isEmpty() && rowDate.compareTo(toDate) > 0) {
                continue;
            }
            tableModel.addRow(row);
        }

        summaryLabel.setText(String.format(
            "<html>Total: <b>%d</b> &nbsp;|&nbsp; Present: <b>%d</b> &nbsp;|&nbsp; Late: <b>%d</b> &nbsp;|&nbsp; Absent: <b>%d</b> &nbsp;|&nbsp; Pending: <b>%d</b> &nbsp;|&nbsp; Rate: <b>%.1f%%</b></html>",
            attendanceReportService.getFilteredBookings().size(),
            attendanceReportService.getPresentCount(),
            attendanceReportService.getLateCount(),
            attendanceReportService.getAbsentCount(),
            attendanceReportService.getPendingCount(),
            attendanceReportService.getAttendanceRate()
        ));
    }

    public JTable getTable() {
        return reportTable;
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JComboBox<String> classFilterCombo;
    private javax.swing.JLabel classFilterLabel;
    private javax.swing.JButton exportCsvBtn;
    private javax.swing.JTextField fromDateField;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JButton refreshBtn;
    private javax.swing.JTable reportTable;
    private javax.swing.JTextField searchField;
    private javax.swing.JLabel searchLabel;
    private javax.swing.JComboBox<String> statusFilterCombo;
    private javax.swing.JLabel statusFilterLabel;
    private javax.swing.JLabel summaryLabel;
    private javax.swing.JLabel titleLabel;
    private javax.swing.JTextField toDateField;
    // End of variables declaration//GEN-END:variables
}
