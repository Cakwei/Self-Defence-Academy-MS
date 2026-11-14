package com.cakwei.self.defence.academy.ms.ui;

import com.cakwei.self.defence.academy.ms.StudentReport;
import com.cakwei.self.defence.academy.ms.User;
import java.awt.Frame;
import java.awt.event.HierarchyEvent;
import java.io.IOException;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

/**
 * Panel for Administrators to manage registered students.
 */
public class ManageStudentPanel extends javax.swing.JPanel {

    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> rowSorter;
    private final StudentReport studentReportService = new StudentReport();
    private boolean isAddDialogOpen = false;

    public ManageStudentPanel() {
        initComponents();
        applyTheme();
        setupTable();
        setupSearchFilter();
        loadTableData();
    }

    private void applyTheme() {
        setBackground(DojoTheme.CANVAS_BG);
        jPanel1.setBackground(DojoTheme.CANVAS_BG);
        jLabel7.setForeground(DojoTheme.TEXT_HEADLINE);
        headcountLabel.setForeground(DojoTheme.TEXT_MUTED);
        jLabel8.setForeground(DojoTheme.TEXT_SUB);
        DojoTheme.stylePrimaryButton(addStudentBtn);
        DojoTheme.styleSecondaryButton(refreshBtn);
        jScrollPane4.setBorder(javax.swing.BorderFactory.createLineBorder(DojoTheme.BORDER_COLOR, 1));
        jScrollPane4.getViewport().setBackground(DojoTheme.CARD_BG);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        searchField = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        addStudentBtn = new javax.swing.JButton();
        refreshBtn = new javax.swing.JButton();
        headcountLabel = new javax.swing.JLabel();
        jScrollPane4 = new javax.swing.JScrollPane();
        studentTable = new javax.swing.JTable();

        addHierarchyListener(this::formHierarchyChanged);

        jPanel1.setBackground(new java.awt.Color(241, 245, 249));

        jLabel7.setFont(new java.awt.Font("Helvetica Neue", 1, 32)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(15, 23, 42));
        jLabel7.setText("Manage Students");

        jLabel8.setForeground(new java.awt.Color(71, 85, 105));
        jLabel8.setText("Search Student:");

        addStudentBtn.setBackground(new java.awt.Color(30, 41, 59));
        addStudentBtn.setForeground(new java.awt.Color(255, 255, 255));
        addStudentBtn.setText("+ Add Student");
        addStudentBtn.addActionListener(this::addStudentBtnActionPerformed);

        refreshBtn.setText("Refresh");
        refreshBtn.addActionListener(this::refreshBtnActionPerformed);

        headcountLabel.setFont(new java.awt.Font("Helvetica Neue", 0, 18)); // NOI18N
        headcountLabel.setForeground(new java.awt.Color(100, 116, 139));
        headcountLabel.setText("Total Students: 0");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addComponent(addStudentBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(refreshBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 373, Short.MAX_VALUE)
                        .addComponent(jLabel8)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(searchField, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel7)
                        .addGap(20, 20, 20)
                        .addComponent(headcountLabel)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(headcountLabel))
                .addGap(12, 12, 12)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(addStudentBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(refreshBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel8)
                    .addComponent(searchField, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(15, Short.MAX_VALUE))
        );

        studentTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {
                "Student ID", "Username", "Email", "Role", "Created At", "Action"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, true
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane4.setViewportView(studentTable);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane4, javax.swing.GroupLayout.DEFAULT_SIZE, 880, Short.MAX_VALUE)
                .addContainerGap())
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane4, javax.swing.GroupLayout.DEFAULT_SIZE, 346, Short.MAX_VALUE)
                .addContainerGap())
        );
    }// </editor-fold>//GEN-END:initComponents

    private void formHierarchyChanged(java.awt.event.HierarchyEvent evt) {//GEN-FIRST:event_formHierarchyChanged
        if ((evt.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing()) {
            loadTableData();
        }
    }//GEN-LAST:event_formHierarchyChanged

    private void addStudentBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_addStudentBtnActionPerformed
        handleAddStudent();
    }//GEN-LAST:event_addStudentBtnActionPerformed

    private void refreshBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_refreshBtnActionPerformed
        loadTableData();
    }//GEN-LAST:event_refreshBtnActionPerformed

    private void setupSearchFilter() {
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                applyFilter();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                applyFilter();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                applyFilter();
            }
        });
        searchField.setToolTipText("Search students by ID, username, or email");
    }

    private void setupTable() {
        DojoTheme.styleTable(studentTable);
        studentTable.setRowHeight(38);

        String[] columnNames = {"Student ID", "Username", "Email", "Role", "Created At", "Action"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 5;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return String.class;
            }
        };
        studentTable.setModel(tableModel);

        rowSorter = new TableRowSorter<>(tableModel);
        studentTable.setRowSorter(rowSorter);

        studentTable.getColumnModel().getColumn(3).setCellRenderer(new StatusBadgeRenderer());

        int actionCol = 5;
        studentTable.getColumnModel().getColumn(actionCol).setMinWidth(160);
        studentTable.getColumnModel().getColumn(actionCol).setMaxWidth(180);
        studentTable.getColumnModel().getColumn(actionCol).setPreferredWidth(170);

        studentTable.getColumnModel().getColumn(actionCol).setCellRenderer(new TableActionRenderer());
        studentTable.getColumnModel().getColumn(actionCol).setCellEditor(new TableActionEditor(new TableActionCallback() {
            @Override
            public void onEdit(int row) {
                handleEditRow(row);
            }

            @Override
            public void onDelete(int row) {
                handleDeleteRow(row);
            }
        }));
    }

    public void loadTableData() {
        if (tableModel == null) return;
        tableModel.setRowCount(0);

        List<User> students = studentReportService.loadAllStudents();
        for (User u : students) {
            tableModel.addRow(new Object[]{
                u.getUserId(),
                u.getUsername(),
                u.getEmail(),
                u.getRole() != null ? u.getRole().name() : "STUDENT",
                u.getCreatedAt(),
                ""
            });
        }
        applyFilter();
    }

    private void applyFilter() {
        if (rowSorter == null) return;

        String query = (searchField != null) ? searchField.getText().trim() : "";
        if (query.isEmpty()) {
            rowSorter.setRowFilter(null);
        } else {
            rowSorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(query)));
        }

        updateHeadcountSummary();
    }

    private void updateHeadcountSummary() {
        studentReportService.generate();
        int total = studentReportService.getTotalStudents();
        int showing = (studentTable != null) ? studentTable.getRowCount() : total;

        String summary = String.format(
            "<html>Total Registered Students: <b>%d</b> &nbsp;|&nbsp; Showing: <b>%d</b></html>",
            total, showing
        );
        headcountLabel.setText(summary);
    }

    private void handleAddStudent() {
        if (isAddDialogOpen) {
            return;
        }
        isAddDialogOpen = true;
        try {
            Frame parentFrame = (Frame) SwingUtilities.getWindowAncestor(this);
            AddStudentDialog dialog = new AddStudentDialog(parentFrame, true, studentReportService);
            dialog.setLocationRelativeTo(this);
            dialog.setVisible(true);

            if (dialog.isCreated()) {
                loadTableData();
            }
        } finally {
            isAddDialogOpen = false;
        }
    }

    private void handleEditRow(int viewRow) {
        if (viewRow < 0 || viewRow >= studentTable.getRowCount()) return;
        int modelRow = studentTable.convertRowIndexToModel(viewRow);
        if (modelRow < 0 || modelRow >= tableModel.getRowCount()) return;

        String userId = String.valueOf(tableModel.getValueAt(modelRow, 0));
        String username = String.valueOf(tableModel.getValueAt(modelRow, 1));
        String email = String.valueOf(tableModel.getValueAt(modelRow, 2));

        Frame parentFrame = (Frame) SwingUtilities.getWindowAncestor(this);
        EditStudentDialog dialog = new EditStudentDialog(parentFrame, true, studentReportService);
        dialog.setRecordData(userId, username, email);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);

        if (dialog.isSaved()) {
            loadTableData();
        }
    }

    private void handleDeleteRow(int viewRow) {
        if (viewRow < 0 || viewRow >= studentTable.getRowCount()) return;
        int modelRow = studentTable.convertRowIndexToModel(viewRow);
        if (modelRow < 0 || modelRow >= tableModel.getRowCount()) return;

        String userId = String.valueOf(tableModel.getValueAt(modelRow, 0));
        String username = String.valueOf(tableModel.getValueAt(modelRow, 1));

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete student:\n\nUsername: " + username + "\nStudent ID: " + userId + "?",
            "Confirm Student Deletion",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                boolean deleted = studentReportService.deleteStudent(userId);
                if (deleted) {
                    loadTableData();
                    JOptionPane.showMessageDialog(this, "Student deleted successfully!", "Deleted", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Student not found.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (IllegalArgumentException | IOException ex) {
                JOptionPane.showMessageDialog(this, "Failed to delete student: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public JTable getTable() {
        return studentTable;
    }

    public JTextField getSearchField() {
        return searchField;
    }

    public JLabel getHeadcountLabel() {
        return headcountLabel;
    }

    public JButton getAddStudentBtn() {
        return addStudentBtn;
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton addStudentBtn;
    private javax.swing.JLabel headcountLabel;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JButton refreshBtn;
    private javax.swing.JTextField searchField;
    private javax.swing.JTable studentTable;
    // End of variables declaration//GEN-END:variables
}
