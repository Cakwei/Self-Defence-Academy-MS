package com.cakwei.self.defence.academy.ms.ui;

import com.cakwei.self.defence.academy.ms.FacilityIssue;
import com.cakwei.self.defence.academy.ms.Session;
import com.cakwei.self.defence.academy.ms.managers.FacilityIssueManager;
import com.cakwei.self.defence.academy.ms.utils.UiUtil;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.Frame;
import java.awt.Window;
import java.util.List;

/**
 * Instructor module panel: Add, view, search, update and delete facility issues.
 */
public class InstructorFacilityIssuePanel extends javax.swing.JPanel {

    private static final String[] COLUMNS =
            {"Issue ID", "Reported By", "Location", "Description", "Date Reported", "Status", "Remarks"};

    private final FacilityIssueManager manager = new FacilityIssueManager();
    private DefaultTableModel tableModel;

    public InstructorFacilityIssuePanel() {
        initComponents();
        setupTable();
        setupStatusFilter();
        applyTheme();
        loadIssues();
    }

    private void setupTable() {
        tableModel = UiUtil.readOnlyModel(COLUMNS);
        issueTable.setModel(tableModel);
        UiUtil.setupTable(issueTable);
        issueTable.getColumnModel().getColumn(3).setPreferredWidth(240);
        issueTable.getColumnModel().getColumn(6).setPreferredWidth(180);
    }

    private void setupStatusFilter() {
        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
        model.addElement(FacilityIssueManager.ALL_STATUSES);
        for (String status : FacilityIssue.STATUSES) {
            model.addElement(status);
        }
        statusFilterBox.setModel(model);
    }

    private void applyTheme() {
        setBackground(DojoTheme.CANVAS_BG);
        headerPanel.setBackground(DojoTheme.CANVAS_BG);
        searchPanel.setBackground(DojoTheme.CARD_BG);
        actionPanel.setBackground(DojoTheme.CARD_BG);
        searchPanel.setBorder(BorderFactory.createLineBorder(DojoTheme.CARD_BORDER, 1));
        actionPanel.setBorder(BorderFactory.createLineBorder(DojoTheme.CARD_BORDER, 1));
        jScrollPane1.getViewport().setBackground(DojoTheme.CARD_BG);
        jScrollPane1.setBorder(BorderFactory.createLineBorder(DojoTheme.CARD_BORDER, 1));

        DojoTheme.styleTable(issueTable);
        issueTable.getColumnModel().getColumn(5).setCellRenderer(new StatusBadgeRenderer());

        DojoTheme.stylePrimaryButton(searchBtn);
        DojoTheme.styleSecondaryButton(showAllBtn);
        DojoTheme.stylePrimaryButton(reportIssueBtn);
        DojoTheme.stylePrimaryButton(editIssueBtn);
        DojoTheme.styleDangerButton(deleteIssueBtn);

        searchField.putClientProperty("JTextField.placeholderText", "Search ID, location, or description...");
    }

    private String getCurrentInstructor() {
        String username = Session.getInstance().getUsername();
        return (username == null || username.isBlank()) ? "ProfJane" : username.trim();
    }

    private Frame getParentFrame() {
        Window window = SwingUtilities.getWindowAncestor(this);
        return (window instanceof Frame) ? (Frame) window : null;
    }

    private void loadIssues() {
        String reporterFilter = myIssuesCheckBox.isSelected() ? getCurrentInstructor() : null;
        String status = (String) statusFilterBox.getSelectedItem();
        List<FacilityIssue> results = manager.searchByReporter(reporterFilter, searchField.getText(), status);

        tableModel.setRowCount(0);
        for (FacilityIssue issue : results) {
            tableModel.addRow(issue.toTableRow());
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        headerPanel = new javax.swing.JPanel();
        titleLabel = new javax.swing.JLabel();
        searchPanel = new javax.swing.JPanel();
        searchLabel = new javax.swing.JLabel();
        searchField = new javax.swing.JTextField();
        statusLabel = new javax.swing.JLabel();
        statusFilterBox = new javax.swing.JComboBox<>();
        myIssuesCheckBox = new javax.swing.JCheckBox();
        searchBtn = new javax.swing.JButton();
        showAllBtn = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        issueTable = new javax.swing.JTable();
        actionPanel = new javax.swing.JPanel();
        reportIssueBtn = new javax.swing.JButton();
        editIssueBtn = new javax.swing.JButton();
        deleteIssueBtn = new javax.swing.JButton();

        setBackground(new java.awt.Color(241, 245, 249));

        headerPanel.setBackground(new java.awt.Color(241, 245, 249));

        titleLabel.setFont(new java.awt.Font("Helvetica Neue", 1, 26)); // NOI18N
        titleLabel.setForeground(new java.awt.Color(15, 23, 42));
        titleLabel.setText("Facility Issues");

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

        searchField.setColumns(18);
        searchField.addActionListener(this::searchFieldActionPerformed);

        statusLabel.setForeground(new java.awt.Color(71, 85, 105));
        statusLabel.setText("Status:");

        statusFilterBox.addActionListener(this::statusFilterBoxActionPerformed);

        myIssuesCheckBox.setSelected(true);
        myIssuesCheckBox.setText("My Issues Only");
        myIssuesCheckBox.addActionListener(this::myIssuesCheckBoxActionPerformed);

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
                .addComponent(searchField, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(statusLabel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(statusFilterBox, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(myIssuesCheckBox)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(searchBtn)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(showAllBtn)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        searchPanelLayout.setVerticalGroup(
            searchPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(searchPanelLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(searchPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(searchLabel)
                    .addComponent(searchField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(statusLabel)
                    .addComponent(statusFilterBox, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(myIssuesCheckBox)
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

        actionPanel.setBackground(new java.awt.Color(255, 255, 255));
        actionPanel.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));

        reportIssueBtn.setText("Report New Issue");
        reportIssueBtn.addActionListener(this::reportIssueBtnActionPerformed);

        editIssueBtn.setText("Update Selected");
        editIssueBtn.addActionListener(this::editIssueBtnActionPerformed);

        deleteIssueBtn.setText("Delete Selected");
        deleteIssueBtn.addActionListener(this::deleteIssueBtnActionPerformed);

        javax.swing.GroupLayout actionPanelLayout = new javax.swing.GroupLayout(actionPanel);
        actionPanel.setLayout(actionPanelLayout);
        actionPanelLayout.setHorizontalGroup(
            actionPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(actionPanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(reportIssueBtn)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(editIssueBtn)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(deleteIssueBtn)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        actionPanelLayout.setVerticalGroup(
            actionPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(actionPanelLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(actionPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(reportIssueBtn)
                    .addComponent(editIssueBtn)
                    .addComponent(deleteIssueBtn))
                .addGap(10, 10, 10))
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
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 880, Short.MAX_VALUE)
                    .addComponent(actionPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(headerPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(searchPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 366, Short.MAX_VALUE)
                .addGap(5, 5, 5)
                .addComponent(actionPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
    }// </editor-fold>//GEN-END:initComponents

    private void searchFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_searchFieldActionPerformed
        loadIssues();
    }//GEN-LAST:event_searchFieldActionPerformed

    private void statusFilterBoxActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_statusFilterBoxActionPerformed
        loadIssues();
    }//GEN-LAST:event_statusFilterBoxActionPerformed

    private void myIssuesCheckBoxActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_myIssuesCheckBoxActionPerformed
        loadIssues();
    }//GEN-LAST:event_myIssuesCheckBoxActionPerformed

    private void searchBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_searchBtnActionPerformed
        loadIssues();
    }//GEN-LAST:event_searchBtnActionPerformed

    private void showAllBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_showAllBtnActionPerformed
        searchField.setText("");
        statusFilterBox.setSelectedItem(FacilityIssueManager.ALL_STATUSES);
        myIssuesCheckBox.setSelected(false);
        loadIssues();
    }//GEN-LAST:event_showAllBtnActionPerformed

    private void reportIssueBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_reportIssueBtnActionPerformed
        ReportFacilityIssueDialog dialog =
                new ReportFacilityIssueDialog(getParentFrame(), getCurrentInstructor());
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            loadIssues();
        }
    }//GEN-LAST:event_reportIssueBtnActionPerformed

    private void editIssueBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_editIssueBtnActionPerformed
        String id = UiUtil.selectedId(issueTable);
        if (id == null) {
            UiUtil.error(this, "Select an issue in the table to update.");
            return;
        }
        FacilityIssue issue = manager.findById(id);
        if (issue == null) {
            UiUtil.error(this, "Selected issue could not be found.");
            return;
        }
        if (!issue.getReportedBy().equalsIgnoreCase(getCurrentInstructor())) {
            UiUtil.error(this, "You can only edit facility issues you reported.");
            return;
        }
        ReportFacilityIssueDialog dialog = new ReportFacilityIssueDialog(getParentFrame(), issue);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            loadIssues();
        }
    }//GEN-LAST:event_editIssueBtnActionPerformed

    private void deleteIssueBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_deleteIssueBtnActionPerformed
        String id = UiUtil.selectedId(issueTable);
        if (id == null) {
            UiUtil.error(this, "Select an issue in the table to delete.");
            return;
        }
        FacilityIssue issue = manager.findById(id);
        if (issue == null) {
            UiUtil.error(this, "Selected issue could not be found.");
            return;
        }
        if (!issue.getReportedBy().equalsIgnoreCase(getCurrentInstructor())) {
            UiUtil.error(this, "You can only delete facility issues you reported.");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete facility issue " + id + " (" + issue.getLocation() + ")? This cannot be undone.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            manager.delete(id);
            UiUtil.info(this, id + " deleted.");
            loadIssues();
        } catch (RuntimeException ex) {
            UiUtil.error(this, ex.getMessage());
        }
    }//GEN-LAST:event_deleteIssueBtnActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel actionPanel;
    private javax.swing.JButton deleteIssueBtn;
    private javax.swing.JButton editIssueBtn;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JTable issueTable;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JCheckBox myIssuesCheckBox;
    private javax.swing.JButton reportIssueBtn;
    private javax.swing.JButton searchBtn;
    private javax.swing.JTextField searchField;
    private javax.swing.JLabel searchLabel;
    private javax.swing.JPanel searchPanel;
    private javax.swing.JButton showAllBtn;
    private javax.swing.JComboBox<String> statusFilterBox;
    private javax.swing.JLabel statusLabel;
    private javax.swing.JLabel titleLabel;
    // End of variables declaration//GEN-END:variables
}
