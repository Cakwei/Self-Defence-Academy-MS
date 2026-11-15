package com.cakwei.self.defence.academy.ms.ui;

import com.cakwei.self.defence.academy.ms.Payment;
import com.cakwei.self.defence.academy.ms.managers.PaymentManager;
import java.awt.event.HierarchyEvent;
import java.io.IOException;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

/**
 * Panel for Administrators to view, search, and filter all student payment records.
 */
public class AdminPaymentRecordsPanel extends javax.swing.JPanel {

    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> rowSorter;
    private final PaymentManager paymentManager;

    public AdminPaymentRecordsPanel() {
        this(new PaymentManager());
    }

    public AdminPaymentRecordsPanel(PaymentManager paymentManager) {
        this.paymentManager = (paymentManager != null) ? paymentManager : new PaymentManager();
        initComponents();
        applyTheme();
        setupTable();
        setupSearchAndFilters();
        loadTableData();
    }

    private void applyTheme() {
        setBackground(DojoTheme.CANVAS_BG);
        jPanel1.setBackground(DojoTheme.CANVAS_BG);
        titleLabel.setForeground(DojoTheme.TEXT_HEADLINE);
        summaryLabel.setForeground(DojoTheme.TEXT_MUTED);
        searchLabel.setForeground(DojoTheme.TEXT_SUB);
        statusLabel.setForeground(DojoTheme.TEXT_SUB);
        DojoTheme.styleSecondaryButton(refreshBtn);
        DojoTheme.styleSecondaryButton(viewReceiptBtn);
        DojoTheme.styleSecondaryButton(exportCsvBtn);
        jScrollPane1.setBorder(javax.swing.BorderFactory.createLineBorder(DojoTheme.BORDER_COLOR, 1));
        jScrollPane1.getViewport().setBackground(DojoTheme.CARD_BG);
        searchField.putClientProperty("JTextField.placeholderText", "Search ID, student, class...");
        fromDateField.putClientProperty("JTextField.placeholderText", "From (YYYY-MM-DD)");
        toDateField.putClientProperty("JTextField.placeholderText", "To (YYYY-MM-DD)");
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        titleLabel = new javax.swing.JLabel();
        summaryLabel = new javax.swing.JLabel();
        statusLabel = new javax.swing.JLabel();
        statusFilterCombo = new javax.swing.JComboBox<>();
        searchLabel = new javax.swing.JLabel();
        searchField = new javax.swing.JTextField();
        fromDateField = new javax.swing.JTextField();
        toDateField = new javax.swing.JTextField();
        refreshBtn = new javax.swing.JButton();
        viewReceiptBtn = new javax.swing.JButton();
        exportCsvBtn = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        paymentsTable = new javax.swing.JTable();

        addHierarchyListener(this::formHierarchyChanged);

        jPanel1.setBackground(new java.awt.Color(241, 245, 249));

        titleLabel.setFont(new java.awt.Font("Helvetica Neue", 1, 32)); // NOI18N
        titleLabel.setForeground(new java.awt.Color(15, 23, 42));
        titleLabel.setText("Payment Records");

        summaryLabel.setFont(new java.awt.Font("Helvetica Neue", 0, 16)); // NOI18N
        summaryLabel.setForeground(new java.awt.Color(100, 116, 139));
        summaryLabel.setText("Transactions: 0");

        statusLabel.setForeground(new java.awt.Color(71, 85, 105));
        statusLabel.setText("Status:");

        statusFilterCombo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All Statuses", "SUCCESS", "PENDING", "REFUNDED" }));

        searchLabel.setForeground(new java.awt.Color(71, 85, 105));
        searchLabel.setText("Search:");

        refreshBtn.setText("Refresh");
        refreshBtn.addActionListener(this::refreshBtnActionPerformed);

        viewReceiptBtn.setText("View Receipt");
        viewReceiptBtn.addActionListener(this::viewReceiptBtnActionPerformed);

        exportCsvBtn.setText("Export CSV");
        exportCsvBtn.addActionListener(this::exportCsvBtnActionPerformed);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(titleLabel)
                        .addGap(20, 20, 20)
                        .addComponent(summaryLabel)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(refreshBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(viewReceiptBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(exportCsvBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 105, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(fromDateField, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(toDateField, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(statusLabel)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(statusFilterCombo, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(searchLabel)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(searchField, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(titleLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(summaryLabel))
                .addGap(12, 12, 12)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(refreshBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(viewReceiptBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(exportCsvBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(fromDateField, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(toDateField, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(statusLabel)
                    .addComponent(statusFilterCombo, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(searchLabel)
                    .addComponent(searchField, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(15, Short.MAX_VALUE))
        );

        paymentsTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Payment ID", "Booking ID", "Student", "Class Name", "Amount ($)", "Date", "Method", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(paymentsTable);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 978, Short.MAX_VALUE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 340, Short.MAX_VALUE)
                .addContainerGap())
        );
    }// </editor-fold>//GEN-END:initComponents

    private void formHierarchyChanged(java.awt.event.HierarchyEvent evt) {//GEN-FIRST:event_formHierarchyChanged
        if ((evt.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing()) {
            loadTableData();
        }
    }//GEN-LAST:event_formHierarchyChanged

    private void refreshBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_refreshBtnActionPerformed
        loadTableData();
    }//GEN-LAST:event_refreshBtnActionPerformed

    private void viewReceiptBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_viewReceiptBtnActionPerformed
        int selectedRow = paymentsTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a payment record to view its receipt.", "Notice", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = paymentsTable.convertRowIndexToModel(selectedRow);
        com.cakwei.self.defence.academy.ms.utils.ReceiptHelper.showReceiptDialog(
                this,
                String.valueOf(tableModel.getValueAt(modelRow, 0)),
                String.valueOf(tableModel.getValueAt(modelRow, 1)),
                String.valueOf(tableModel.getValueAt(modelRow, 2)),
                String.valueOf(tableModel.getValueAt(modelRow, 3)),
                String.valueOf(tableModel.getValueAt(modelRow, 4)),
                String.valueOf(tableModel.getValueAt(modelRow, 5)),
                String.valueOf(tableModel.getValueAt(modelRow, 6)),
                String.valueOf(tableModel.getValueAt(modelRow, 7))
        );
    }//GEN-LAST:event_viewReceiptBtnActionPerformed

    private void exportCsvBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_exportCsvBtnActionPerformed
        com.cakwei.self.defence.academy.ms.utils.CsvExportUtil.exportTableToCsv(this, paymentsTable, "payment_records.csv");
    }//GEN-LAST:event_exportCsvBtnActionPerformed

    private void setupTable() {
        DojoTheme.styleTable(paymentsTable);
        paymentsTable.setRowHeight(34);

        String[] cols = {"Payment ID", "Booking ID", "Student", "Class Name", "Amount ($)", "Date", "Method", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        paymentsTable.setModel(tableModel);
        rowSorter = new TableRowSorter<>(tableModel);
        paymentsTable.setRowSorter(rowSorter);

        paymentsTable.getColumnModel().getColumn(7).setCellRenderer(new StatusBadgeRenderer());
    }

    private void setupSearchAndFilters() {
        statusFilterCombo.setModel(new DefaultComboBoxModel<>(new String[]{
            "All Statuses", "SUCCESS", "PENDING", "REFUNDED"
        }));
        statusFilterCombo.addActionListener(e -> loadTableData());

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                loadTableData();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                loadTableData();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                loadTableData();
            }
        });

        DocumentListener dateListener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { loadTableData(); }
            @Override
            public void removeUpdate(DocumentEvent e) { loadTableData(); }
            @Override
            public void changedUpdate(DocumentEvent e) { loadTableData(); }
        };
        fromDateField.getDocument().addDocumentListener(dateListener);
        toDateField.getDocument().addDocumentListener(dateListener);
    }

    public void loadTableData() {
        if (tableModel == null) return;
        tableModel.setRowCount(0);

        String query = searchField != null ? searchField.getText() : "";
        String statusFilter = statusFilterCombo != null ? String.valueOf(statusFilterCombo.getSelectedItem()) : "All Statuses";
        String fromDate = fromDateField != null ? fromDateField.getText().trim() : "";
        String toDate = toDateField != null ? toDateField.getText().trim() : "";

        try {
            List<Payment> payments = paymentManager.searchAllPayments(query, statusFilter);
            List<Payment> filtered = new java.util.ArrayList<>();
            for (Payment p : payments) {
                String d = p.getPaymentDate() != null ? p.getPaymentDate().trim() : "";
                if (!fromDate.isEmpty() && !d.isEmpty() && d.compareTo(fromDate) < 0) {
                    continue;
                }
                if (!toDate.isEmpty() && !d.isEmpty() && d.compareTo(toDate) > 0) {
                    continue;
                }
                filtered.add(p);
                tableModel.addRow(new Object[]{
                    p.getPaymentId(),
                    p.getBookingId(),
                    p.getStudentUsername(),
                    p.getClassName(),
                    String.format("%.2f", p.getAmount()),
                    p.getPaymentDate(),
                    p.getPaymentMethod(),
                    p.getStatus()
                });
            }
            double totalCollected = paymentManager.calculateTotalAmount(filtered);
            summaryLabel.setText(String.format(
                "<html>Records: <b>%d</b> &nbsp;|&nbsp; Collected (SUCCESS): <b>$%.2f</b></html>",
                filtered.size(), totalCollected
            ));
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Failed to load payment records: " + ex.getMessage(), "File Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public JTable getTable() {
        return paymentsTable;
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton exportCsvBtn;
    private javax.swing.JTextField fromDateField;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable paymentsTable;
    private javax.swing.JButton refreshBtn;
    private javax.swing.JTextField searchField;
    private javax.swing.JLabel searchLabel;
    private javax.swing.JComboBox<String> statusFilterCombo;
    private javax.swing.JLabel statusLabel;
    private javax.swing.JLabel summaryLabel;
    private javax.swing.JLabel titleLabel;
    private javax.swing.JTextField toDateField;
    private javax.swing.JButton viewReceiptBtn;
    // End of variables declaration//GEN-END:variables
}
