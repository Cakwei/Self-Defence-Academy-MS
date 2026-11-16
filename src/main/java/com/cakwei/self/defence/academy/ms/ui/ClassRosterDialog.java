package com.cakwei.self.defence.academy.ms.ui;

import com.cakwei.self.defence.academy.ms.ClassBooking;
import com.cakwei.self.defence.academy.ms.managers.BookingManager;
import com.cakwei.self.defence.academy.ms.utils.UiUtil;

import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.table.DefaultTableModel;
import java.awt.Frame;
import java.io.IOException;
import java.util.List;

/**
 * Dialog displaying the enrolled student roster for a specific class.
 */
public class ClassRosterDialog extends javax.swing.JDialog {

    private final String classId;
    private final String className;
    private final BookingManager bookingManager;
    private DefaultTableModel rosterModel;

    public ClassRosterDialog(Frame parent, String classId, String className, BookingManager bookingManager) {
        super(parent, "Enrolled Roster - " + classId, true);
        this.classId = classId;
        this.className = className;
        this.bookingManager = bookingManager;
        initComponents();
        applyTheme();
        loadRoster();
        setLocationRelativeTo(parent);
    }

    private void applyTheme() {
        getContentPane().setBackground(DojoTheme.CANVAS_BG);
        contentPanel.setBackground(DojoTheme.CANVAS_BG);
        buttonPanel.setBackground(DojoTheme.CANVAS_BG);
        DojoTheme.styleSecondaryButton(closeBtn);
        DojoTheme.styleTable(rosterTable);
        rosterTable.setRowHeight(28);
        rosterScrollPane.getViewport().setBackground(DojoTheme.CARD_BG);
        rosterScrollPane.setBorder(BorderFactory.createLineBorder(DojoTheme.CARD_BORDER, 1));
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
    }

    private void loadRoster() {
        rosterModel = new DefaultTableModel(
                new Object[]{"Booking ID", "Student", "Booking Status", "Payment", "Attendance"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        rosterTable.setModel(rosterModel);
        rosterTable.getColumnModel().getColumn(2).setCellRenderer(new StatusBadgeRenderer());
        rosterTable.getColumnModel().getColumn(3).setCellRenderer(new StatusBadgeRenderer());
        rosterTable.getColumnModel().getColumn(4).setCellRenderer(new StatusBadgeRenderer());

        try {
            List<ClassBooking> all = bookingManager.getAllBookings();
            for (ClassBooking b : all) {
                if (classId != null && classId.equalsIgnoreCase(b.getClassId())
                        && !"CANCELLED".equalsIgnoreCase(b.getStatus())) {
                    rosterModel.addRow(new Object[]{
                            b.getBookingId(),
                            b.getStudentUsername(),
                            b.getStatus(),
                            b.getPaymentStatus(),
                            b.getAttendanceStatus()
                    });
                }
            }
            String titleName = (className != null && !className.isBlank()) ? className + " (" + classId + ")" : classId;
            headerLabel.setText("Enrolled Roster - " + titleName);
            summaryLabel.setText(rosterModel.getRowCount() + " enrolled student(s)");
        } catch (IOException ex) {
            UiUtil.error(this, "Failed to load roster: " + ex.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        contentPanel = new javax.swing.JPanel();
        headerLabel = new javax.swing.JLabel();
        summaryLabel = new javax.swing.JLabel();
        rosterScrollPane = new javax.swing.JScrollPane();
        rosterTable = new javax.swing.JTable();
        buttonPanel = new javax.swing.JPanel();
        closeBtn = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        contentPanel.setBackground(new java.awt.Color(241, 245, 249));

        headerLabel.setFont(new java.awt.Font("Helvetica Neue", 1, 18)); // NOI18N
        headerLabel.setForeground(new java.awt.Color(15, 23, 42));
        headerLabel.setText("Enrolled Roster");

        summaryLabel.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        summaryLabel.setForeground(new java.awt.Color(71, 85, 105));
        summaryLabel.setText("0 enrolled student(s)");

        rosterTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Booking ID", "Student", "Booking Status", "Payment", "Attendance"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        rosterScrollPane.setViewportView(rosterTable);

        javax.swing.GroupLayout contentPanelLayout = new javax.swing.GroupLayout(contentPanel);
        contentPanel.setLayout(contentPanelLayout);
        contentPanelLayout.setHorizontalGroup(
            contentPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(contentPanelLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(contentPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(headerLabel)
                    .addComponent(summaryLabel)
                    .addComponent(rosterScrollPane, javax.swing.GroupLayout.DEFAULT_SIZE, 588, Short.MAX_VALUE))
                .addGap(16, 16, 16))
        );
        contentPanelLayout.setVerticalGroup(
            contentPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(contentPanelLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(headerLabel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(summaryLabel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(rosterScrollPane, javax.swing.GroupLayout.DEFAULT_SIZE, 260, Short.MAX_VALUE)
                .addContainerGap())
        );

        buttonPanel.setBackground(new java.awt.Color(241, 245, 249));
        buttonPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 10));

        closeBtn.setText("Close");
        closeBtn.addActionListener(this::closeBtnActionPerformed);
        buttonPanel.add(closeBtn);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(contentPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(buttonPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(contentPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(buttonPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void closeBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_closeBtnActionPerformed
        dispose();
    }//GEN-LAST:event_closeBtnActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel buttonPanel;
    private javax.swing.JButton closeBtn;
    private javax.swing.JPanel contentPanel;
    private javax.swing.JLabel headerLabel;
    private javax.swing.JScrollPane rosterScrollPane;
    private javax.swing.JTable rosterTable;
    private javax.swing.JLabel summaryLabel;
    // End of variables declaration//GEN-END:variables
}
