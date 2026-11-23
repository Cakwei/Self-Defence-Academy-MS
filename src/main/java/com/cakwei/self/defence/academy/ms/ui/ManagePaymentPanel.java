package com.cakwei.self.defence.academy.ms.ui;

import com.cakwei.self.defence.academy.ms.ClassBooking;
import com.cakwei.self.defence.academy.ms.Payment;
import com.cakwei.self.defence.academy.ms.RevenueReport;
import com.cakwei.self.defence.academy.ms.Session;
import com.cakwei.self.defence.academy.ms.managers.BookingManager;
import com.cakwei.self.defence.academy.ms.managers.PaymentManager;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.GridLayout;
import java.io.IOException;
import java.util.List;

public class ManagePaymentPanel extends javax.swing.JPanel {

    private final BookingManager bookingManager = new BookingManager();
    private final PaymentManager paymentManager = new PaymentManager();
    private final RevenueReport revenueService = new RevenueReport();

    private DefaultTableModel pendingModel;
    private DefaultTableModel historyModel;
    private TableRowSorter<DefaultTableModel> historySorter;

    public ManagePaymentPanel() {
        initComponents();
        setupTableModels();
        applyZenDojoTheme();
        setupSearchFilter();
        loadPendingBookings();
        loadPaymentHistory();
    }

    private void applyZenDojoTheme() {
        setBackground(DojoTheme.CANVAS_BG);
        headerPanel.setBackground(DojoTheme.CANVAS_BG);

        pendingPanel.setBackground(DojoTheme.CARD_BG);
        historyPanel.setBackground(DojoTheme.CARD_BG);
        pendingPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DojoTheme.CARD_BORDER, 1),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));
        historyPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DojoTheme.CARD_BORDER, 1),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));

        jScrollPane1.getViewport().setBackground(DojoTheme.CARD_BG);
        jScrollPane2.getViewport().setBackground(DojoTheme.CARD_BG);
        jScrollPane1.setBorder(BorderFactory.createLineBorder(DojoTheme.CARD_BORDER, 1));
        jScrollPane2.setBorder(BorderFactory.createLineBorder(DojoTheme.CARD_BORDER, 1));

        DojoTheme.styleTable(pendingTable);
        DojoTheme.styleTable(historyTable);
        pendingTable.getColumnModel().getColumn(6).setCellRenderer(new StatusBadgeRenderer());
        historyTable.getColumnModel().getColumn(6).setCellRenderer(new StatusBadgeRenderer());

        DojoTheme.stylePrimaryButton(payBtn);
        DojoTheme.styleSecondaryButton(refreshBtn);
        DojoTheme.styleSecondaryButton(viewReceiptBtn);

        historySearchField.putClientProperty("JTextField.placeholderText", "Search history...");
    }

    private void setupTableModels() {
        pendingModel = (DefaultTableModel) pendingTable.getModel();
        pendingTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        pendingTable.setRowHeight(26);

        historyModel = (DefaultTableModel) historyTable.getModel();
        historySorter = new TableRowSorter<>(historyModel);
        historyTable.setRowSorter(historySorter);
        historyTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        historyTable.setRowHeight(26);
    }

    private void setupSearchFilter() {
        historySearchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filterHistory(); }
            public void removeUpdate(DocumentEvent e) { filterHistory(); }
            public void changedUpdate(DocumentEvent e) { filterHistory(); }
        });
    }

    private void filterHistory() {
        String query = historySearchField.getText().trim();
        if (query.isEmpty()) {
            historySorter.setRowFilter(null);
        } else {
            historySorter.setRowFilter(RowFilter.regexFilter("(?i)" + query));
        }
    }

    public void loadPendingBookings() {
        pendingModel.setRowCount(0);
        String username = getActiveUsername();
        try {
            bookingManager.autoCancelExpiredUnpaidBookings();
            List<ClassBooking> list = bookingManager.getBookingsByStudent(username);
            for (ClassBooking cb : list) {
                if ("UNPAID".equalsIgnoreCase(cb.getPaymentStatus()) && !"CANCELLED".equalsIgnoreCase(cb.getStatus())) {
                    pendingModel.addRow(new Object[]{
                            cb.getBookingId(),
                            cb.getClassName(),
                            cb.getInstructorName(),
                            cb.getScheduleDate(),
                            cb.getScheduleTime(),
                            String.format("%.2f", cb.getFee()),
                            cb.getStatus()
                    });
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Failed to load pending payments: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void loadPaymentHistory() {
        historyModel.setRowCount(0);
        String username = getActiveUsername();
        try {
            List<Payment> list = paymentManager.getPaymentsByStudent(username);
            for (Payment p : list) {
                historyModel.addRow(new Object[]{
                        p.getPaymentId(),
                        p.getBookingId(),
                        p.getClassName(),
                        String.format("%.2f", p.getAmount()),
                        p.getPaymentDate(),
                        p.getPaymentMethod(),
                        p.getStatus()
                });
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Failed to load payment history: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String getActiveUsername() {
        String username = Session.getInstance().getUsername();
        return (username != null && !username.isBlank()) ? username : "AlexM";
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        headerPanel = new javax.swing.JPanel();
        titleLabel = new javax.swing.JLabel();
        pendingPanel = new javax.swing.JPanel();
        pendingTitleLabel = new javax.swing.JLabel();
        payBtn = new javax.swing.JButton();
        refreshBtn = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        pendingTable = new javax.swing.JTable();
        historyPanel = new javax.swing.JPanel();
        historyTitleLabel = new javax.swing.JLabel();
        historySearchLabel = new javax.swing.JLabel();
        historySearchField = new javax.swing.JTextField();
        viewReceiptBtn = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        historyTable = new javax.swing.JTable();

        headerPanel.setBackground(new java.awt.Color(241, 245, 249));

        titleLabel.setFont(new java.awt.Font("Helvetica Neue", 1, 26)); // NOI18N
        titleLabel.setForeground(new java.awt.Color(15, 23, 42));
        titleLabel.setText("Manage Payments");

        javax.swing.GroupLayout headerPanelLayout = new javax.swing.GroupLayout(headerPanel);
        headerPanel.setLayout(headerPanelLayout);
        headerPanelLayout.setHorizontalGroup(
            headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(headerPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(titleLabel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        headerPanelLayout.setVerticalGroup(
            headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(headerPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(titleLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0))
        );

        pendingPanel.setBorder(javax.swing.BorderFactory.createTitledBorder("Unpaid / Pending Class Registrations"));

        pendingTitleLabel.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        pendingTitleLabel.setText("Select a booking to make payment:");

        payBtn.setBackground(new java.awt.Color(79, 70, 229));
        payBtn.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        payBtn.setForeground(new java.awt.Color(255, 255, 255));
        payBtn.setText("Pay for Selected Class");
        payBtn.addActionListener(this::payBtnActionPerformed);

        refreshBtn.setText("Refresh");
        refreshBtn.addActionListener(this::refreshBtnActionPerformed);

        pendingTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Booking ID", "Class Name", "Instructor", "Date", "Time", "Amount Due ($)", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(pendingTable);

        javax.swing.GroupLayout pendingPanelLayout = new javax.swing.GroupLayout(pendingPanel);
        pendingPanel.setLayout(pendingPanelLayout);
        pendingPanelLayout.setHorizontalGroup(
            pendingPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pendingPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pendingPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 856, Short.MAX_VALUE)
                    .addGroup(pendingPanelLayout.createSequentialGroup()
                        .addComponent(pendingTitleLabel)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(refreshBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(payBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        pendingPanelLayout.setVerticalGroup(
            pendingPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pendingPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pendingPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(pendingTitleLabel)
                    .addComponent(payBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(refreshBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 145, Short.MAX_VALUE)
                .addContainerGap())
        );

        historyPanel.setBorder(javax.swing.BorderFactory.createTitledBorder("Past Payment Records"));

        historyTitleLabel.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        historyTitleLabel.setText("Payment History:");

        historySearchLabel.setText("Filter Records:");

        viewReceiptBtn.setText("View Receipt");
        viewReceiptBtn.addActionListener(this::viewReceiptBtnActionPerformed);

        historyTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Payment ID", "Booking ID", "Class Name", "Amount ($)", "Date", "Payment Method", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane2.setViewportView(historyTable);

        javax.swing.GroupLayout historyPanelLayout = new javax.swing.GroupLayout(historyPanel);
        historyPanel.setLayout(historyPanelLayout);
        historyPanelLayout.setHorizontalGroup(
            historyPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(historyPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(historyPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 856, Short.MAX_VALUE)
                    .addGroup(historyPanelLayout.createSequentialGroup()
                        .addComponent(historyTitleLabel)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(historySearchLabel)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(historySearchField, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(viewReceiptBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        historyPanelLayout.setVerticalGroup(
            historyPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(historyPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(historyPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(historyTitleLabel)
                    .addComponent(historySearchField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(historySearchLabel)
                    .addComponent(viewReceiptBtn))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 150, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(headerPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pendingPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(historyPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(headerPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pendingPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(historyPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
    }// </editor-fold>//GEN-END:initComponents

    private void refreshBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_refreshBtnActionPerformed
        loadPendingBookings();
        loadPaymentHistory();
    }//GEN-LAST:event_refreshBtnActionPerformed

    private void viewReceiptBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_viewReceiptBtnActionPerformed
        int selectedRow = historyTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a payment record to view its receipt.", "Notice", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = historyTable.convertRowIndexToModel(selectedRow);
        String studentName = Session.getInstance().getUsername();
        com.cakwei.self.defence.academy.ms.utils.ReceiptHelper.showReceiptDialog(
                this,
                String.valueOf(historyModel.getValueAt(modelRow, 0)),
                String.valueOf(historyModel.getValueAt(modelRow, 1)),
                studentName,
                String.valueOf(historyModel.getValueAt(modelRow, 2)),
                String.valueOf(historyModel.getValueAt(modelRow, 3)),
                String.valueOf(historyModel.getValueAt(modelRow, 4)),
                String.valueOf(historyModel.getValueAt(modelRow, 5)),
                String.valueOf(historyModel.getValueAt(modelRow, 6))
        );
    }//GEN-LAST:event_viewReceiptBtnActionPerformed

    private void payBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_payBtnActionPerformed
        int selectedRow = pendingTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an unpaid booking to pay.", "Notice", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = pendingTable.convertRowIndexToModel(selectedRow);
        String bookingId = (String) pendingModel.getValueAt(modelRow, 0);

        try {
            ClassBooking booking = bookingManager.getBookingById(bookingId);
            if (booking == null) {
                JOptionPane.showMessageDialog(this, "Booking not found.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String[] methods = {"Credit Card", "Debit Card", "Online Banking", "Cash"};
            JComboBox<String> methodCombo = new JComboBox<>(methods);

            JPanel form = new JPanel(new GridLayout(0, 1, 6, 6));
            form.add(new JLabel("Booking ID: " + booking.getBookingId()));
            form.add(new JLabel("Class: " + booking.getClassName()));
            form.add(new JLabel("Instructor: " + booking.getInstructorName()));
            form.add(new JLabel("Amount Due: $" + String.format("%.2f", booking.getFee())));
            form.add(new JLabel("Select Payment Method:"));
            form.add(methodCombo);

            int result = JOptionPane.showConfirmDialog(
                    this,
                    form,
                    "Process Payment",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );

            if (result == JOptionPane.OK_OPTION) {
                String chosenMethod = (String) methodCombo.getSelectedItem();
                Payment payment = paymentManager.processPayment(booking, chosenMethod, revenueService);

                JOptionPane.showMessageDialog(
                        this,
                        "Payment successful!\nPayment ID: " + payment.getPaymentId() + "\nAmount: $" + String.format("%.2f", payment.getAmount()) + "\nRevenue report updated.",
                        "Payment Confirmation",
                        JOptionPane.INFORMATION_MESSAGE
                );

                loadPendingBookings();
                loadPaymentHistory();
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Payment failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_payBtnActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel headerPanel;
    private javax.swing.JPanel historyPanel;
    private javax.swing.JTextField historySearchField;
    private javax.swing.JLabel historySearchLabel;
    private javax.swing.JTable historyTable;
    private javax.swing.JLabel historyTitleLabel;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JButton payBtn;
    private javax.swing.JPanel pendingPanel;
    private javax.swing.JTable pendingTable;
    private javax.swing.JLabel pendingTitleLabel;
    private javax.swing.JButton refreshBtn;
    private javax.swing.JLabel titleLabel;
    private javax.swing.JButton viewReceiptBtn;
    // End of variables declaration//GEN-END:variables
}
