package com.cakwei.self.defence.academy.ms.ui;

import com.cakwei.self.defence.academy.ms.ClassBooking;
import com.cakwei.self.defence.academy.ms.Role;
import com.cakwei.self.defence.academy.ms.Session;
import com.cakwei.self.defence.academy.ms.managers.BookingManager;
import java.awt.event.HierarchyEvent;
import java.io.IOException;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

/**
 * Panel for Attendance Officers to mark and update student attendance on class bookings.
 */
public class MarkAttendancePanel extends javax.swing.JPanel {

    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> rowSorter;
    private final BookingManager bookingManager;
    private boolean isPopulatingFilter = false;

    public MarkAttendancePanel() {
        this(new BookingManager());
    }

    public MarkAttendancePanel(BookingManager bookingManager) {
        this.bookingManager = (bookingManager != null) ? bookingManager : new BookingManager();
        initComponents();
        applyTheme();
        setupTable();
        setupFilters();
        loadTableData();
    }

    private void applyTheme() {
        setBackground(DojoTheme.CANVAS_BG);
        headerPanel.setBackground(DojoTheme.CANVAS_BG);
        titleLabel.setForeground(DojoTheme.TEXT_HEADLINE);
        summaryLabel.setForeground(DojoTheme.TEXT_MUTED);
        classFilterLabel.setForeground(DojoTheme.TEXT_SUB);
        statusFilterLabel.setForeground(DojoTheme.TEXT_SUB);
        searchLabel.setForeground(DojoTheme.TEXT_SUB);

        DojoTheme.stylePrimaryButton(presentBtn);
        DojoTheme.styleSecondaryButton(lateBtn);
        DojoTheme.styleDangerButton(absentBtn);
        DojoTheme.styleSecondaryButton(pendingBtn);
        DojoTheme.styleSecondaryButton(refreshBtn);

        jScrollPane1.setBorder(javax.swing.BorderFactory.createLineBorder(DojoTheme.BORDER_COLOR, 1));
        jScrollPane1.getViewport().setBackground(DojoTheme.CARD_BG);
        searchField.putClientProperty("JTextField.placeholderText", "Search booking, student, class...");
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        headerPanel = new javax.swing.JPanel();
        titleLabel = new javax.swing.JLabel();
        summaryLabel = new javax.swing.JLabel();
        presentBtn = new javax.swing.JButton();
        lateBtn = new javax.swing.JButton();
        absentBtn = new javax.swing.JButton();
        pendingBtn = new javax.swing.JButton();
        refreshBtn = new javax.swing.JButton();
        classFilterLabel = new javax.swing.JLabel();
        classFilterCombo = new javax.swing.JComboBox<>();
        statusFilterLabel = new javax.swing.JLabel();
        statusFilterCombo = new javax.swing.JComboBox<>();
        searchLabel = new javax.swing.JLabel();
        searchField = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        attendanceTable = new javax.swing.JTable();

        addHierarchyListener(this::formHierarchyChanged);

        headerPanel.setBackground(new java.awt.Color(241, 245, 249));

        titleLabel.setFont(new java.awt.Font("Helvetica Neue", 1, 32)); // NOI18N
        titleLabel.setForeground(new java.awt.Color(15, 23, 42));
        titleLabel.setText("Mark Attendance");

        summaryLabel.setFont(new java.awt.Font("Helvetica Neue", 0, 16)); // NOI18N
        summaryLabel.setForeground(new java.awt.Color(100, 116, 139));
        summaryLabel.setText("Active Bookings: 0");

        presentBtn.setText("Mark Present");
        presentBtn.addActionListener(this::presentBtnActionPerformed);

        lateBtn.setText("Mark Late");
        lateBtn.addActionListener(this::lateBtnActionPerformed);

        absentBtn.setText("Mark Absent");
        absentBtn.addActionListener(this::absentBtnActionPerformed);

        pendingBtn.setText("Reset Pending");
        pendingBtn.addActionListener(this::pendingBtnActionPerformed);

        refreshBtn.setText("Refresh");
        refreshBtn.addActionListener(this::refreshBtnActionPerformed);

        classFilterLabel.setForeground(new java.awt.Color(71, 85, 105));
        classFilterLabel.setText("Class:");

        classFilterCombo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All Classes" }));

        statusFilterLabel.setForeground(new java.awt.Color(71, 85, 105));
        statusFilterLabel.setText("Status:");

        statusFilterCombo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All Statuses", "PENDING", "PRESENT", "LATE", "ABSENT" }));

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
                        .addComponent(presentBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lateBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(absentBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(pendingBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(refreshBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(headerPanelLayout.createSequentialGroup()
                        .addComponent(classFilterLabel)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(classFilterCombo, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(statusFilterLabel)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(statusFilterCombo, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(searchLabel)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(searchField, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 140, Short.MAX_VALUE)))
                .addContainerGap())
        );
        headerPanelLayout.setVerticalGroup(
            headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(headerPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(titleLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(summaryLabel))
                .addGap(10, 10, 10)
                .addGroup(headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(presentBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lateBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(absentBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(pendingBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(refreshBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(classFilterLabel)
                    .addComponent(classFilterCombo, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(statusFilterLabel)
                    .addComponent(statusFilterCombo, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(searchLabel)
                    .addComponent(searchField, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(12, Short.MAX_VALUE))
        );

        attendanceTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {
                "Booking ID", "Student", "Class Name", "Instructor", "Date", "Time", "Booking Status", "Attendance"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(attendanceTable);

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
            loadTableData();
        }
    }//GEN-LAST:event_formHierarchyChanged

    private void presentBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_presentBtnActionPerformed
        markSelectedAttendance("PRESENT");
    }//GEN-LAST:event_presentBtnActionPerformed

    private void lateBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_lateBtnActionPerformed
        markSelectedAttendance("LATE");
    }//GEN-LAST:event_lateBtnActionPerformed

    private void absentBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_absentBtnActionPerformed
        markSelectedAttendance("ABSENT");
    }//GEN-LAST:event_absentBtnActionPerformed

    private void pendingBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_pendingBtnActionPerformed
        markSelectedAttendance("PENDING");
    }//GEN-LAST:event_pendingBtnActionPerformed

    private void refreshBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_refreshBtnActionPerformed
        loadTableData();
    }//GEN-LAST:event_refreshBtnActionPerformed

    private void setupTable() {
        DojoTheme.styleTable(attendanceTable);
        attendanceTable.setRowHeight(34);
        attendanceTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        String[] cols = {"Booking ID", "Student", "Class Name", "Instructor", "Date", "Time", "Booking Status", "Attendance"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        attendanceTable.setModel(tableModel);
        rowSorter = new TableRowSorter<>(tableModel);
        attendanceTable.setRowSorter(rowSorter);

        attendanceTable.getColumnModel().getColumn(6).setCellRenderer(new StatusBadgeRenderer());
        attendanceTable.getColumnModel().getColumn(7).setCellRenderer(new StatusBadgeRenderer());
    }

    private void setupFilters() {
        classFilterCombo.addActionListener(e -> {
            if (!isPopulatingFilter) {
                applyQueryAndPopulateTable();
            }
        });
        statusFilterCombo.addActionListener(e -> applyQueryAndPopulateTable());

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                applyQueryAndPopulateTable();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                applyQueryAndPopulateTable();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                applyQueryAndPopulateTable();
            }
        });
    }

    public void loadTableData() {
        try {
            bookingManager.autoClosePastPendingAttendance();
        } catch (IOException ignored) {
        }
        populateClassFilter();
        applyQueryAndPopulateTable();
    }

    private void populateClassFilter() {
        isPopulatingFilter = true;
        try {
            Object currentSelection = classFilterCombo.getSelectedItem();
            Set<String> classNames = new TreeSet<>();
            for (ClassBooking cb : bookingManager.getAllBookings()) {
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
            // Keep default All Classes if file cannot be read
        } finally {
            isPopulatingFilter = false;
        }
    }

    private void applyQueryAndPopulateTable() {
        if (tableModel == null) return;
        tableModel.setRowCount(0);

        String classFilter = classFilterCombo.getSelectedItem() != null ? classFilterCombo.getSelectedItem().toString() : "All Classes";
        String statusFilter = statusFilterCombo.getSelectedItem() != null ? statusFilterCombo.getSelectedItem().toString() : "All Statuses";
        String query = searchField != null ? searchField.getText() : "";

        try {
            List<ClassBooking> rows = bookingManager.searchBookingsForAttendance(classFilter, statusFilter, query);
            int present = 0;
            int pending = 0;
            for (ClassBooking cb : rows) {
                tableModel.addRow(new Object[]{
                    cb.getBookingId(),
                    cb.getStudentUsername(),
                    cb.getClassName(),
                    cb.getInstructorName(),
                    cb.getScheduleDate(),
                    cb.getScheduleTime(),
                    cb.getStatus(),
                    cb.getAttendanceStatus()
                });
                if ("PRESENT".equalsIgnoreCase(cb.getAttendanceStatus())) {
                    present++;
                } else if ("PENDING".equalsIgnoreCase(cb.getAttendanceStatus())) {
                    pending++;
                }
            }
            summaryLabel.setText(String.format(
                "<html>Showing: <b>%d</b> &nbsp;|&nbsp; Present: <b>%d</b> &nbsp;|&nbsp; Pending: <b>%d</b></html>",
                rows.size(), present, pending
            ));
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Failed to load bookings: " + ex.getMessage(), "File Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void markSelectedAttendance(String newStatus) {
        int viewRow = attendanceTable.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a booking row first.", "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int modelRow = attendanceTable.convertRowIndexToModel(viewRow);
        String bookingId = String.valueOf(tableModel.getValueAt(modelRow, 0));
        String rowInstructor = String.valueOf(tableModel.getValueAt(modelRow, 3));

        Session session = Session.getInstance();
        if (session.isLoggedIn() && session.getRole() == Role.INSTRUCTOR) {
            String currentUsername = session.getUsername();
            if (currentUsername == null || !currentUsername.equalsIgnoreCase(rowInstructor)) {
                JOptionPane.showMessageDialog(
                    this,
                    "Instructors can only update attendance for their own classes.\nOnly an Attendance Officer, Manager, or Admin can update attendance for other instructors.",
                    "Permission Denied",
                    JOptionPane.WARNING_MESSAGE
                );
                return;
            }
        }

        try {
            boolean updated = bookingManager.updateAttendanceStatus(bookingId, newStatus);
            if (updated) {
                applyQueryAndPopulateTable();
            } else {
                JOptionPane.showMessageDialog(this, "Booking not found: " + bookingId, "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (IllegalArgumentException | IOException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public JTable getTable() {
        return attendanceTable;
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton absentBtn;
    private javax.swing.JTable attendanceTable;
    private javax.swing.JComboBox<String> classFilterCombo;
    private javax.swing.JLabel classFilterLabel;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JButton lateBtn;
    private javax.swing.JButton pendingBtn;
    private javax.swing.JButton presentBtn;
    private javax.swing.JButton refreshBtn;
    private javax.swing.JTextField searchField;
    private javax.swing.JLabel searchLabel;
    private javax.swing.JComboBox<String> statusFilterCombo;
    private javax.swing.JLabel statusFilterLabel;
    private javax.swing.JLabel summaryLabel;
    private javax.swing.JLabel titleLabel;
    // End of variables declaration//GEN-END:variables
}
