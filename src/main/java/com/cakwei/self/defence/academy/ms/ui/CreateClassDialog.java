package com.cakwei.self.defence.academy.ms.ui;

import com.cakwei.self.defence.academy.ms.ClassSchedule;
import com.cakwei.self.defence.academy.ms.Session;
import com.cakwei.self.defence.academy.ms.managers.ClassManager;
import com.cakwei.self.defence.academy.ms.utils.UiUtil;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JDialog;
import java.awt.Frame;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Dialog for instructors to create a new class schedule.
 */
public class CreateClassDialog extends javax.swing.JDialog {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private final ClassManager classManager;
    private boolean saved = false;

    public CreateClassDialog(Frame parent, ClassManager classManager) {
        super(parent, "Create New Class", true);
        this.classManager = classManager;
        initComponents();
        setupTimeDropdowns();
        applyTheme();
        setLocationRelativeTo(parent);
    }

    private void setupTimeDropdowns() {
        List<String> startTimes = new ArrayList<>();
        LocalTime t = LocalTime.of(8, 0);
        LocalTime last = LocalTime.of(20, 0);
        while (!t.isAfter(last)) {
            startTimes.add(t.format(TIME_FMT));
            t = t.plusMinutes(30);
        }
        startTimeCombo.setModel(new DefaultComboBoxModel<>(startTimes.toArray(new String[0])));
        startTimeCombo.setSelectedItem("10:00");

        durationCombo.setModel(new DefaultComboBoxModel<>(new String[]{"60 mins", "90 mins", "120 mins"}));
        durationCombo.setSelectedItem("90 mins");

        startTimeCombo.addActionListener(e -> updateCalculatedTime());
        durationCombo.addActionListener(e -> updateCalculatedTime());
        updateCalculatedTime();
    }

    private void updateCalculatedTime() {
        calculatedTimeLabel.setText("Calculated Time: " + calculateTimeRange());
    }

    private String calculateTimeRange() {
        String startStr = (String) startTimeCombo.getSelectedItem();
        String durStr = (String) durationCombo.getSelectedItem();
        if (startStr == null || durStr == null) {
            return "10:00 - 11:30";
        }
        int minutes = Integer.parseInt(durStr.split(" ")[0]);
        LocalTime start = LocalTime.parse(startStr, TIME_FMT);
        LocalTime end = start.plusMinutes(minutes);
        return start.format(TIME_FMT) + " - " + end.format(TIME_FMT);
    }

    private void applyTheme() {
        getContentPane().setBackground(DojoTheme.CANVAS_BG);
        formPanel.setBackground(DojoTheme.CANVAS_BG);
        buttonPanel.setBackground(DojoTheme.CANVAS_BG);
        DojoTheme.stylePrimaryButton(createBtn);
        DojoTheme.styleSecondaryButton(cancelBtn);
        datePicker.setSelectedDate(LocalDate.now());
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
    }

    public boolean isSaved() {
        return saved;
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        formPanel = new javax.swing.JPanel();
        headerLabel = new javax.swing.JLabel();
        nameLabel = new javax.swing.JLabel();
        nameField = new javax.swing.JTextField();
        disciplineLabel = new javax.swing.JLabel();
        disciplineField = new javax.swing.JTextField();
        dateLabel = new javax.swing.JLabel();
        datePicker = new com.cakwei.self.defence.academy.ms.ui.DatePicker();
        startTimeLabel = new javax.swing.JLabel();
        startTimeCombo = new javax.swing.JComboBox<>();
        durationLabel = new javax.swing.JLabel();
        durationCombo = new javax.swing.JComboBox<>();
        calculatedTimeLabel = new javax.swing.JLabel();
        feeLabel = new javax.swing.JLabel();
        feeField = new javax.swing.JTextField();
        capacityLabel = new javax.swing.JLabel();
        capacityField = new javax.swing.JTextField();
        buttonPanel = new javax.swing.JPanel();
        cancelBtn = new javax.swing.JButton();
        createBtn = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setResizable(false);

        formPanel.setBackground(new java.awt.Color(241, 245, 249));

        headerLabel.setFont(new java.awt.Font("Helvetica Neue", 1, 18)); // NOI18N
        headerLabel.setForeground(new java.awt.Color(15, 23, 42));
        headerLabel.setText("Create New Class");

        nameLabel.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        nameLabel.setForeground(new java.awt.Color(71, 85, 105));
        nameLabel.setText("Class Name:");

        nameField.setColumns(20);

        disciplineLabel.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        disciplineLabel.setForeground(new java.awt.Color(71, 85, 105));
        disciplineLabel.setText("Discipline:");

        disciplineField.setColumns(20);

        dateLabel.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        dateLabel.setForeground(new java.awt.Color(71, 85, 105));
        dateLabel.setText("Date:");

        startTimeLabel.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        startTimeLabel.setForeground(new java.awt.Color(71, 85, 105));
        startTimeLabel.setText("Start Time:");

        durationLabel.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        durationLabel.setForeground(new java.awt.Color(71, 85, 105));
        durationLabel.setText("Duration:");

        calculatedTimeLabel.setFont(new java.awt.Font("Helvetica Neue", 1, 12)); // NOI18N
        calculatedTimeLabel.setForeground(new java.awt.Color(79, 70, 229));
        calculatedTimeLabel.setText("Calculated Time: 10:00 - 11:30");

        feeLabel.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        feeLabel.setForeground(new java.awt.Color(71, 85, 105));
        feeLabel.setText("Fee ($):");

        feeField.setColumns(20);
        feeField.setText("120.00");

        capacityLabel.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        capacityLabel.setForeground(new java.awt.Color(71, 85, 105));
        capacityLabel.setText("Max Capacity:");

        capacityField.setColumns(20);
        capacityField.setText("20");

        javax.swing.GroupLayout formPanelLayout = new javax.swing.GroupLayout(formPanel);
        formPanel.setLayout(formPanelLayout);
        formPanelLayout.setHorizontalGroup(
            formPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(formPanelLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(formPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(headerLabel)
                    .addComponent(nameLabel)
                    .addComponent(nameField, javax.swing.GroupLayout.DEFAULT_SIZE, 368, Short.MAX_VALUE)
                    .addComponent(disciplineLabel)
                    .addComponent(disciplineField)
                    .addComponent(dateLabel)
                    .addComponent(datePicker, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(formPanelLayout.createSequentialGroup()
                        .addGroup(formPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(startTimeLabel)
                            .addComponent(startTimeCombo, javax.swing.GroupLayout.PREFERRED_SIZE, 176, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(formPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(durationLabel)
                            .addComponent(durationCombo, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addComponent(calculatedTimeLabel)
                    .addComponent(feeLabel)
                    .addComponent(feeField)
                    .addComponent(capacityLabel)
                    .addComponent(capacityField))
                .addGap(16, 16, 16))
        );
        formPanelLayout.setVerticalGroup(
            formPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(formPanelLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(headerLabel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(nameLabel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(nameField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(disciplineLabel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(disciplineField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(dateLabel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(datePicker, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(formPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(startTimeLabel)
                    .addComponent(durationLabel))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(formPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(startTimeCombo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(durationCombo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(calculatedTimeLabel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(feeLabel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(feeField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(capacityLabel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(capacityField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        buttonPanel.setBackground(new java.awt.Color(241, 245, 249));
        buttonPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 10));

        cancelBtn.setText("Cancel");
        cancelBtn.addActionListener(this::cancelBtnActionPerformed);
        buttonPanel.add(cancelBtn);

        createBtn.setText("Create Class");
        createBtn.addActionListener(this::createBtnActionPerformed);
        buttonPanel.add(createBtn);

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

    private void createBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_createBtnActionPerformed
        String name = nameField.getText().trim();
        String discipline = disciplineField.getText().trim();
        LocalDate selectedDate = datePicker.getSelectedDate();
        String date = (selectedDate != null) ? selectedDate.toString() : "";
        String time = calculateTimeRange();

        if (name.isEmpty() || discipline.isEmpty() || date.isEmpty() || time.isEmpty()) {
            UiUtil.error(this, "All fields are required.");
            return;
        }
        if (selectedDate.isBefore(LocalDate.now())) {
            UiUtil.error(this, "Class date cannot be in the past.");
            return;
        }
        if (name.contains(",") || discipline.contains(",")) {
            UiUtil.error(this, "Fields cannot contain commas.");
            return;
        }

        try {
            double fee = Double.parseDouble(feeField.getText().trim());
            int cap = Integer.parseInt(capacityField.getText().trim());
            if (fee < 0 || cap <= 0) {
                UiUtil.error(this, "Fee must be >= 0 and capacity > 0.");
                return;
            }

            String instructor = Session.getInstance().getUsername();
            if (instructor == null || instructor.isBlank()) {
                instructor = "ProfJane";
            }

            String newId;
            do {
                newId = "CLS-" + (1000 + (int) (Math.random() * 9000));
            } while (classManager.getClassById(newId) != null);

            ClassSchedule cs = new ClassSchedule(newId, name, discipline, instructor, date, time, fee, cap, "AVAILABLE");
            classManager.saveClass(cs);
            saved = true;
            UiUtil.info(this, "Class " + newId + " created successfully.");
            dispose();
        } catch (NumberFormatException ex) {
            UiUtil.error(this, "Invalid fee or capacity number.");
        } catch (IOException ex) {
            UiUtil.error(this, "Failed to save class: " + ex.getMessage());
        }
    }//GEN-LAST:event_createBtnActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel buttonPanel;
    private javax.swing.JLabel calculatedTimeLabel;
    private javax.swing.JButton cancelBtn;
    private javax.swing.JTextField capacityField;
    private javax.swing.JLabel capacityLabel;
    private javax.swing.JButton createBtn;
    private javax.swing.JLabel dateLabel;
    private com.cakwei.self.defence.academy.ms.ui.DatePicker datePicker;
    private javax.swing.JTextField disciplineField;
    private javax.swing.JLabel disciplineLabel;
    private javax.swing.JComboBox<String> durationCombo;
    private javax.swing.JLabel durationLabel;
    private javax.swing.JTextField feeField;
    private javax.swing.JLabel feeLabel;
    private javax.swing.JPanel formPanel;
    private javax.swing.JLabel headerLabel;
    private javax.swing.JTextField nameField;
    private javax.swing.JLabel nameLabel;
    private javax.swing.JComboBox<String> startTimeCombo;
    private javax.swing.JLabel startTimeLabel;
    // End of variables declaration//GEN-END:variables
}
