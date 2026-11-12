package com.cakwei.self.defence.academy.ms.ui;

import com.cakwei.self.defence.academy.ms.FacilityIssue;
import com.cakwei.self.defence.academy.ms.managers.FacilityIssueManager;
import com.cakwei.self.defence.academy.ms.utils.UiUtil;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.table.DefaultTableModel;
import java.util.List;

/** View, search and update facility problems reported by instructors. */
public class FacilityProblemPanel extends javax.swing.JPanel {

    private static final String[] COLUMNS =
            {"Issue ID", "Reported By", "Location", "Description", "Date Reported", "Status", "Remarks"};

    private final FacilityIssueManager manager = new FacilityIssueManager();
    private DefaultTableModel tableModel;

    public FacilityProblemPanel() {
        initComponents();
        setupTable();
        setupComboBoxes();
        applyTheme();
        runSearch();
        clearDetails();
    }

    private void setupTable() {
        tableModel = UiUtil.readOnlyModel(COLUMNS);
        issueTable.setModel(tableModel);
        UiUtil.setupTable(issueTable);
        issueTable.getColumnModel().getColumn(3).setPreferredWidth(260);
        issueTable.getColumnModel().getColumn(6).setPreferredWidth(200);
        issueTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelectedIssue();
            }
        });
    }

    private void setupComboBoxes() {
        DefaultComboBoxModel<String> filterModel = new DefaultComboBoxModel<>();
        filterModel.addElement(FacilityIssueManager.ALL_STATUSES);
        for (String status : FacilityIssue.STATUSES) {
            filterModel.addElement(status);
        }
        statusFilterBox.setModel(filterModel);
        statusBox.setModel(new DefaultComboBoxModel<>(FacilityIssue.STATUSES));
    }

    private void applyTheme() {
        setBackground(DojoTheme.CANVAS_BG);
        headerPanel.setBackground(DojoTheme.CANVAS_BG);
        searchPanel.setBackground(DojoTheme.CARD_BG);
        updatePanel.setBackground(DojoTheme.CARD_BG);
        searchPanel.setBorder(BorderFactory.createLineBorder(DojoTheme.CARD_BORDER, 1));
        updatePanel.setBorder(BorderFactory.createLineBorder(DojoTheme.CARD_BORDER, 1));
        jScrollPane1.getViewport().setBackground(DojoTheme.CARD_BG);
        jScrollPane1.setBorder(BorderFactory.createLineBorder(DojoTheme.CARD_BORDER, 1));

        DojoTheme.styleTable(issueTable);
        issueTable.getColumnModel().getColumn(5).setCellRenderer(new StatusBadgeRenderer());

        DojoTheme.stylePrimaryButton(searchBtn);
        DojoTheme.styleSecondaryButton(showAllBtn);
        DojoTheme.stylePrimaryButton(updateBtn);

        searchField.putClientProperty("JTextField.placeholderText", "Search ID, reporter, location, or issue...");
        remarksField.putClientProperty("JTextField.placeholderText", "Add resolution or progress notes...");
    }

    private void runSearch() {
        List<FacilityIssue> results =
                manager.search(searchField.getText(), (String) statusFilterBox.getSelectedItem());
        tableModel.setRowCount(0);
        for (FacilityIssue issue : results) {
            tableModel.addRow(issue.toTableRow());
        }
    }

    private void showSelectedIssue() {
        String id = UiUtil.selectedId(issueTable);
        if (id == null) {
            return;
        }
        FacilityIssue issue = manager.findById(id);
        if (issue == null) {
            return;
        }
        detailsArea.setText("Issue ID: " + issue.getId()
                + "\nReported by: " + issue.getReportedBy() + " on " + issue.getDateReported()
                + "\nLocation: " + issue.getLocation()
                + "\nProblem: " + issue.getDescription()
                + "\nCurrent status: " + issue.getStatus());
        statusBox.setSelectedItem(issue.getStatus());
        remarksField.setText(issue.getRemarks());
    }

    private void clearDetails() {
        issueTable.clearSelection();
        detailsArea.setText("Select an issue from the table to view and update it.");
        if (statusBox.getItemCount() > 0) {
            statusBox.setSelectedIndex(0);
        }
        remarksField.setText("");
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        headerPanel = new javax.swing.JPanel();
        titleLabel = new javax.swing.JLabel();
        searchPanel = new javax.swing.JPanel();
        searchLabel = new javax.swing.JLabel();
        searchField = new javax.swing.JTextField();
        statusFilterLabel = new javax.swing.JLabel();
        statusFilterBox = new javax.swing.JComboBox<>();
        searchBtn = new javax.swing.JButton();
        showAllBtn = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        issueTable = new javax.swing.JTable();
        updatePanel = new javax.swing.JPanel();
        detailsScrollPane = new javax.swing.JScrollPane();
        detailsArea = new javax.swing.JTextArea();
        newStatusLabel = new javax.swing.JLabel();
        statusBox = new javax.swing.JComboBox<>();
        remarksLabel = new javax.swing.JLabel();
        remarksField = new javax.swing.JTextField();
        updateBtn = new javax.swing.JButton();

        setBackground(new java.awt.Color(241, 245, 249));

        headerPanel.setBackground(new java.awt.Color(241, 245, 249));

        titleLabel.setFont(new java.awt.Font("Helvetica Neue", 1, 26)); // NOI18N
        titleLabel.setForeground(new java.awt.Color(15, 23, 42));
        titleLabel.setText("Facility Problem Management");

        javax.swing.GroupLayout headerPanelLayout = new javax.swing.GroupLayout(headerPanel);
        headerPanel.setLayout(headerPanelLayout);
        headerPanelLayout.setHorizontalGroup(
            headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(headerPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(titleLabel)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        headerPanelLayout.setVerticalGroup(
            headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(headerPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(titleLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        searchPanel.setBackground(new java.awt.Color(255, 255, 255));
        searchPanel.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));

        searchLabel.setForeground(new java.awt.Color(71, 85, 105));
        searchLabel.setText("Search:");

        searchField.setColumns(20);
        searchField.addActionListener(this::searchFieldActionPerformed);

        statusFilterLabel.setForeground(new java.awt.Color(71, 85, 105));
        statusFilterLabel.setText("Status:");

        statusFilterBox.addActionListener(this::statusFilterBoxActionPerformed);

        searchBtn.setText("Search");
        searchBtn.addActionListener(this::searchBtnActionPerformed);

        showAllBtn.setText("Reset Filter");
        showAllBtn.addActionListener(this::showAllBtnActionPerformed);

        javax.swing.GroupLayout searchPanelLayout = new javax.swing.GroupLayout(searchPanel);
        searchPanel.setLayout(searchPanelLayout);
        searchPanelLayout.setHorizontalGroup(
            searchPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(searchPanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(searchLabel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(searchField, javax.swing.GroupLayout.PREFERRED_SIZE, 240, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(statusFilterLabel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(statusFilterBox, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(searchBtn)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(showAllBtn)
                .addContainerGap(94, Short.MAX_VALUE))
        );
        searchPanelLayout.setVerticalGroup(
            searchPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(searchPanelLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(searchPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(searchLabel)
                    .addComponent(searchField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(statusFilterLabel)
                    .addComponent(statusFilterBox, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(searchBtn)
                    .addComponent(showAllBtn))
                .addGap(10, 10, 10))
        );

        issueTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Issue ID", "Reported By", "Location", "Description", "Date Reported", "Status", "Remarks"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(issueTable);

        updatePanel.setBackground(new java.awt.Color(255, 255, 255));
        updatePanel.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));

        detailsScrollPane.setBorder(javax.swing.BorderFactory.createTitledBorder("Selected Issue"));

        detailsArea.setEditable(false);
        detailsArea.setColumns(50);
        detailsArea.setLineWrap(true);
        detailsArea.setRows(4);
        detailsArea.setWrapStyleWord(true);
        detailsScrollPane.setViewportView(detailsArea);

        newStatusLabel.setText("New Status:");

        remarksLabel.setText("Remarks:");

        remarksField.setColumns(35);

        updateBtn.setText("Update Issue");
        updateBtn.addActionListener(this::updateBtnActionPerformed);

        javax.swing.GroupLayout updatePanelLayout = new javax.swing.GroupLayout(updatePanel);
        updatePanel.setLayout(updatePanelLayout);
        updatePanelLayout.setHorizontalGroup(
            updatePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(updatePanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(updatePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(detailsScrollPane)
                    .addGroup(updatePanelLayout.createSequentialGroup()
                        .addComponent(newStatusLabel)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(statusBox, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(remarksLabel)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(remarksField, javax.swing.GroupLayout.PREFERRED_SIZE, 1, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(updateBtn)))
                .addGap(12, 12, 12))
        );
        updatePanelLayout.setVerticalGroup(
            updatePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(updatePanelLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(detailsScrollPane, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(updatePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(newStatusLabel)
                    .addComponent(statusBox, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(remarksLabel)
                    .addComponent(remarksField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(updateBtn))
                .addContainerGap(12, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(headerPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(searchPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane1)
                    .addComponent(updatePanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(headerPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(searchPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 256, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(updatePanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
    }// </editor-fold>//GEN-END:initComponents

    private void searchFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_searchFieldActionPerformed
        runSearch();
    }//GEN-LAST:event_searchFieldActionPerformed

    private void statusFilterBoxActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_statusFilterBoxActionPerformed
        runSearch();
    }//GEN-LAST:event_statusFilterBoxActionPerformed

    private void searchBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_searchBtnActionPerformed
        runSearch();
    }//GEN-LAST:event_searchBtnActionPerformed

    private void showAllBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_showAllBtnActionPerformed
        searchField.setText("");
        statusFilterBox.setSelectedItem(FacilityIssueManager.ALL_STATUSES);
        runSearch();
    }//GEN-LAST:event_showAllBtnActionPerformed

    private void updateBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_updateBtnActionPerformed
        String id = UiUtil.selectedId(issueTable);
        if (id == null) {
            UiUtil.error(this, "Select an issue in the table first.");
            return;
        }
        String newStatus = (String) statusBox.getSelectedItem();
        try {
            manager.updateIssue(id, newStatus, remarksField.getText());
            UiUtil.info(this, id + " updated to \"" + newStatus + "\".");
            runSearch();
            clearDetails();
        } catch (RuntimeException ex) {
            UiUtil.error(this, ex.getMessage());
        }
    }//GEN-LAST:event_updateBtnActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTextArea detailsArea;
    private javax.swing.JScrollPane detailsScrollPane;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JTable issueTable;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel newStatusLabel;
    private javax.swing.JTextField remarksField;
    private javax.swing.JLabel remarksLabel;
    private javax.swing.JButton searchBtn;
    private javax.swing.JTextField searchField;
    private javax.swing.JLabel searchLabel;
    private javax.swing.JPanel searchPanel;
    private javax.swing.JButton showAllBtn;
    private javax.swing.JComboBox<String> statusBox;
    private javax.swing.JComboBox<String> statusFilterBox;
    private javax.swing.JLabel statusFilterLabel;
    private javax.swing.JLabel titleLabel;
    private javax.swing.JButton updateBtn;
    private javax.swing.JPanel updatePanel;
    // End of variables declaration//GEN-END:variables
}
