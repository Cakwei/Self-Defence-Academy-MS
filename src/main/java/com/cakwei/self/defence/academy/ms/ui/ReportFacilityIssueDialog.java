package com.cakwei.self.defence.academy.ms.ui;

import com.cakwei.self.defence.academy.ms.FacilityIssue;
import com.cakwei.self.defence.academy.ms.managers.FacilityIssueManager;
import com.cakwei.self.defence.academy.ms.utils.UiUtil;

import javax.swing.JDialog;
import java.awt.Frame;

/**
 * Dialog for the Instructor module to report a new facility issue or update an existing one.
 */
public class ReportFacilityIssueDialog extends javax.swing.JDialog {

    private final FacilityIssueManager manager = new FacilityIssueManager();
    private final String instructorId;
    private final FacilityIssue editingIssue;
    private boolean saved = false;

    public ReportFacilityIssueDialog(Frame parent, String instructorId) {
        this(parent, instructorId, null);
    }

    public ReportFacilityIssueDialog(Frame parent, FacilityIssue existingIssue) {
        this(parent, existingIssue != null ? existingIssue.getReportedBy() : "", existingIssue);
    }

    private ReportFacilityIssueDialog(Frame parent, String instructorId, FacilityIssue existingIssue) {
        super(parent, existingIssue == null ? "Report Facility Problem" : "Update Facility Problem", true);
        this.instructorId = instructorId;
        this.editingIssue = existingIssue;
        initComponents();
        applyTheme();
        populateFields();
        setLocationRelativeTo(parent);
    }

    private void applyTheme() {
        getContentPane().setBackground(DojoTheme.CANVAS_BG);
        formPanel.setBackground(DojoTheme.CANVAS_BG);
        buttonPanel.setBackground(DojoTheme.CANVAS_BG);
        DojoTheme.stylePrimaryButton(submitBtn);
        DojoTheme.styleSecondaryButton(cancelBtn);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
    }

    private void populateFields() {
        if (editingIssue != null) {
            setTitle("Update Facility Problem (" + editingIssue.getId() + ")");
            headerLabel.setText("Update Issue " + editingIssue.getId());
            submitBtn.setText("Save Changes");
            locationField.setText(editingIssue.getLocation());
            descriptionArea.setText(editingIssue.getDescription());
        } else {
            setTitle("Report Facility Problem");
            headerLabel.setText("Report Facility Problem");
            submitBtn.setText("Submit");
        }
    }

    public boolean isSaved() {
        return saved;
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        formPanel = new javax.swing.JPanel();
        headerLabel = new javax.swing.JLabel();
        locationLabel = new javax.swing.JLabel();
        locationField = new javax.swing.JTextField();
        descriptionLabel = new javax.swing.JLabel();
        descriptionScrollPane = new javax.swing.JScrollPane();
        descriptionArea = new javax.swing.JTextArea();
        buttonPanel = new javax.swing.JPanel();
        cancelBtn = new javax.swing.JButton();
        submitBtn = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setResizable(false);

        formPanel.setBackground(new java.awt.Color(241, 245, 249));

        headerLabel.setFont(new java.awt.Font("Helvetica Neue", 1, 18)); // NOI18N
        headerLabel.setForeground(new java.awt.Color(15, 23, 42));
        headerLabel.setText("Report Facility Problem");

        locationLabel.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        locationLabel.setForeground(new java.awt.Color(71, 85, 105));
        locationLabel.setText("Location (e.g. Training Room A):");

        locationField.setColumns(20);

        descriptionLabel.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        descriptionLabel.setForeground(new java.awt.Color(71, 85, 105));
        descriptionLabel.setText("Description of the problem:");

        descriptionArea.setColumns(20);
        descriptionArea.setLineWrap(true);
        descriptionArea.setRows(4);
        descriptionArea.setWrapStyleWord(true);
        descriptionScrollPane.setViewportView(descriptionArea);

        javax.swing.GroupLayout formPanelLayout = new javax.swing.GroupLayout(formPanel);
        formPanel.setLayout(formPanelLayout);
        formPanelLayout.setHorizontalGroup(
            formPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(formPanelLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(formPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(headerLabel)
                    .addComponent(locationLabel)
                    .addComponent(locationField)
                    .addComponent(descriptionLabel)
                    .addComponent(descriptionScrollPane, javax.swing.GroupLayout.DEFAULT_SIZE, 368, Short.MAX_VALUE))
                .addGap(16, 16, 16))
        );
        formPanelLayout.setVerticalGroup(
            formPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(formPanelLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(headerLabel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(locationLabel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(locationField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(descriptionLabel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(descriptionScrollPane, javax.swing.GroupLayout.DEFAULT_SIZE, 110, Short.MAX_VALUE)
                .addContainerGap())
        );

        buttonPanel.setBackground(new java.awt.Color(241, 245, 249));
        buttonPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 10));

        cancelBtn.setText("Cancel");
        cancelBtn.addActionListener(this::cancelBtnActionPerformed);
        buttonPanel.add(cancelBtn);

        submitBtn.setText("Submit");
        submitBtn.addActionListener(this::submitBtnActionPerformed);
        buttonPanel.add(submitBtn);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(formPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(buttonPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(formPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(buttonPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void cancelBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cancelBtnActionPerformed
        dispose();
    }//GEN-LAST:event_cancelBtnActionPerformed

    private void submitBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_submitBtnActionPerformed
        try {
            if (editingIssue == null) {
                FacilityIssue issue = manager.reportIssue(instructorId,
                        locationField.getText(), descriptionArea.getText());
                UiUtil.info(this, "Problem reported as " + issue.getId()
                        + ". The Facilities Officer will look into it.");
            } else {
                manager.updateByInstructor(editingIssue.getId(),
                        locationField.getText(), descriptionArea.getText());
                UiUtil.info(this, editingIssue.getId() + " updated successfully.");
            }
            saved = true;
            dispose();
        } catch (RuntimeException ex) {
            UiUtil.error(this, ex.getMessage());
        }
    }//GEN-LAST:event_submitBtnActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel buttonPanel;
    private javax.swing.JButton cancelBtn;
    private javax.swing.JTextArea descriptionArea;
    private javax.swing.JLabel descriptionLabel;
    private javax.swing.JScrollPane descriptionScrollPane;
    private javax.swing.JPanel formPanel;
    private javax.swing.JLabel headerLabel;
    private javax.swing.JTextField locationField;
    private javax.swing.JLabel locationLabel;
    private javax.swing.JButton submitBtn;
    // End of variables declaration//GEN-END:variables
}
