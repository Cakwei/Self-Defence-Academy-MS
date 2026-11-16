package com.cakwei.self.defence.academy.ms.ui;

import com.cakwei.self.defence.academy.ms.ClassBooking;
import com.cakwei.self.defence.academy.ms.InstructorRating;
import com.cakwei.self.defence.academy.ms.Role;
import com.cakwei.self.defence.academy.ms.Session;
import com.cakwei.self.defence.academy.ms.managers.BookingManager;
import com.cakwei.self.defence.academy.ms.managers.RatingManager;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class InstructorRatingPanel extends javax.swing.JPanel {

    private final RatingManager ratingManager = new RatingManager();
    private final BookingManager bookingManager = new BookingManager();

    private DefaultTableModel ratingsModel;
    private TableRowSorter<DefaultTableModel> ratingsSorter;
    private final Map<String, List<ClassBooking>> instructorBookingsMap = new LinkedHashMap<>();
    private final List<ClassBooking> currentInstructorBookings = new ArrayList<>();
    private boolean isPopulatingOptions = false;

    public InstructorRatingPanel() {
        initComponents();
        classComboBox.setEditable(false);
        instructorComboBox.addActionListener(e -> {
            if (!isPopulatingOptions) {
                updateClassOptionsForSelectedInstructor();
            }
        });
        setupTableModels();
        applyTheme();
        applyRoleMode();
        setupSearchFilter();
        populateInstructorOptions();
        loadRatingsTable();
    }

    private void applyRoleMode() {
        if (Session.getInstance().getRole() == Role.INSTRUCTOR) {
            formPanel.setVisible(false);
            titleLabel.setText("My Ratings & Reviews");
        }
    }

    private void applyTheme() {
        setBackground(DojoTheme.CANVAS_BG);
        headerPanel.setBackground(DojoTheme.CANVAS_BG);

        formPanel.setBackground(DojoTheme.CARD_BG);
        ratingsPanel.setBackground(DojoTheme.CARD_BG);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DojoTheme.CARD_BORDER, 1),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));
        ratingsPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DojoTheme.CARD_BORDER, 1),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));

        jScrollPane1.getViewport().setBackground(DojoTheme.CARD_BG);
        jScrollPane1.setBorder(BorderFactory.createLineBorder(DojoTheme.CARD_BORDER, 1));

        DojoTheme.styleTable(ratingsTable);
        DojoTheme.stylePrimaryButton(submitRatingBtn);
        DojoTheme.styleSecondaryButton(refreshBtn);

        searchField.putClientProperty("JTextField.placeholderText", "Search ratings...");
    }

    private void setupTableModels() {
        ratingsModel = (DefaultTableModel) ratingsTable.getModel();
        ratingsSorter = new TableRowSorter<>(ratingsModel);
        ratingsTable.setRowSorter(ratingsSorter);
        ratingsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ratingsTable.setRowHeight(26);
    }

    private void setupSearchFilter() {
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filterRatings(); }
            public void removeUpdate(DocumentEvent e) { filterRatings(); }
            public void changedUpdate(DocumentEvent e) { filterRatings(); }
        });
    }

    private void filterRatings() {
        String query = searchField.getText().trim();
        if (query.isEmpty()) {
            ratingsSorter.setRowFilter(null);
        } else {
            ratingsSorter.setRowFilter(RowFilter.regexFilter("(?i)" + query));
        }
    }

    private void populateInstructorOptions() {
        String username = Session.getInstance().getUsername();
        if (username == null || username.isBlank()) {
            username = "AlexM";
        }

        isPopulatingOptions = true;
        instructorBookingsMap.clear();
        currentInstructorBookings.clear();
        instructorComboBox.removeAllItems();
        classComboBox.removeAllItems();
        try {
            List<ClassBooking> bookings = bookingManager.getBookingsByStudent(username);
            for (ClassBooking cb : bookings) {
                if ("CANCELLED".equalsIgnoreCase(cb.getStatus()) || !"PAID".equalsIgnoreCase(cb.getPaymentStatus())) {
                    continue;
                }
                String inst = cb.getInstructorName();
                String cls = cb.getClassName();
                if (inst != null && !inst.isBlank() && cls != null && !cls.isBlank()) {
                    instructorBookingsMap
                            .computeIfAbsent(inst.trim(), k -> new ArrayList<>())
                            .add(cb);
                }
            }

            if (instructorBookingsMap.isEmpty()) {
                submitRatingBtn.setEnabled(false);
                submitRatingBtn.setToolTipText("You must have a paid, non-cancelled booking before submitting a rating.");
            } else {
                for (String inst : instructorBookingsMap.keySet()) {
                    instructorComboBox.addItem(inst);
                }
                submitRatingBtn.setEnabled(true);
                submitRatingBtn.setToolTipText(null);
            }
        } catch (IOException e) {
            submitRatingBtn.setEnabled(false);
        } finally {
            isPopulatingOptions = false;
        }
        updateClassOptionsForSelectedInstructor();
    }

    private void updateClassOptionsForSelectedInstructor() {
        classComboBox.removeAllItems();
        currentInstructorBookings.clear();
        Object selectedInst = instructorComboBox.getSelectedItem();
        if (selectedInst == null) {
            return;
        }
        List<ClassBooking> bookings = instructorBookingsMap.get(selectedInst.toString());
        if (bookings != null) {
            for (ClassBooking cb : bookings) {
                currentInstructorBookings.add(cb);
                classComboBox.addItem(cb.getBookingId() + " - " + cb.getClassName()
                        + " (" + cb.getScheduleDate() + " " + cb.getScheduleTime() + ")");
            }
        }
    }

    public void loadRatingsTable() {
        ratingsModel.setRowCount(0);
        try {
            boolean isInstructor = Session.getInstance().getRole() == Role.INSTRUCTOR;
            String currentUser = Session.getInstance().getUsername();
            List<InstructorRating> list = (isInstructor && currentUser != null && !currentUser.isBlank())
                    ? ratingManager.getRatingsForInstructor(currentUser)
                    : ratingManager.getAllRatings();
            for (InstructorRating r : list) {
                String stars = "★".repeat(Math.max(1, Math.min(5, r.getScore())));
                ratingsModel.addRow(new Object[]{
                        r.getRatingId(),
                        r.getStudentUsername(),
                        r.getInstructorName(),
                        r.getClassName(),
                        r.getScore() + " (" + stars + ")",
                        r.getFeedback(),
                        r.getRatingDate()
                });
            }

            if (isInstructor && currentUser != null && !currentUser.isBlank()) {
                double myAvg = ratingManager.getAverageScoreForInstructor(currentUser);
                summaryLabel.setText(String.format("My Average Rating (%s): %.1f ★ | Total Reviews: %d",
                        currentUser, myAvg, list.size()));
            } else {
                double janeAvg = ratingManager.getAverageScoreForInstructor("ProfJane");
                double alanAvg = ratingManager.getAverageScoreForInstructor("DrAlan");
                summaryLabel.setText(String.format("Average Ratings — ProfJane: %.1f ★ | DrAlan: %.1f ★ | Total Reviews: %d",
                        janeAvg, alanAvg, list.size()));
            }

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Failed to load ratings: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        headerPanel = new javax.swing.JPanel();
        titleLabel = new javax.swing.JLabel();
        formPanel = new javax.swing.JPanel();
        instLabel = new javax.swing.JLabel();
        instructorComboBox = new javax.swing.JComboBox<>();
        classLabel = new javax.swing.JLabel();
        classComboBox = new javax.swing.JComboBox<>();
        scoreLabel = new javax.swing.JLabel();
        scoreComboBox = new javax.swing.JComboBox<>();
        feedbackLabel = new javax.swing.JLabel();
        feedbackField = new javax.swing.JTextField();
        submitRatingBtn = new javax.swing.JButton();
        ratingsPanel = new javax.swing.JPanel();
        summaryLabel = new javax.swing.JLabel();
        searchLabel = new javax.swing.JLabel();
        searchField = new javax.swing.JTextField();
        refreshBtn = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        ratingsTable = new javax.swing.JTable();

        headerPanel.setBackground(new java.awt.Color(241, 245, 249));

        titleLabel.setFont(new java.awt.Font("Helvetica Neue", 1, 26)); // NOI18N
        titleLabel.setForeground(new java.awt.Color(15, 23, 42));
        titleLabel.setText("Instructor Ratings & Reviews");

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

        formPanel.setBorder(javax.swing.BorderFactory.createTitledBorder("Give Instructor Rating"));

        instLabel.setText("Instructor:");

        instructorComboBox.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "ProfJane", "DrAlan" }));

        classLabel.setText("Class:");

        classComboBox.setEditable(true);
        classComboBox.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Judo Fundamentals", "Karate Advanced Kata", "Taekwondo Sparring", "MMA Ground & Pound", "Boxing Basics" }));

        scoreLabel.setText("Score:");

        scoreComboBox.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "5 - ★★★★★ (Excellent)", "4 - ★★★★☆ (Very Good)", "3 - ★★★☆☆ (Good)", "2 - ★★☆☆☆ (Fair)", "1 - ★☆☆☆☆ (Poor)" }));

        feedbackLabel.setText("Feedback:");

        submitRatingBtn.setBackground(new java.awt.Color(79, 70, 229));
        submitRatingBtn.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        submitRatingBtn.setForeground(new java.awt.Color(255, 255, 255));
        submitRatingBtn.setText("Submit Rating");
        submitRatingBtn.addActionListener(this::submitRatingBtnActionPerformed);

        javax.swing.GroupLayout formPanelLayout = new javax.swing.GroupLayout(formPanel);
        formPanel.setLayout(formPanelLayout);
        formPanelLayout.setHorizontalGroup(
            formPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(formPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(formPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(formPanelLayout.createSequentialGroup()
                        .addComponent(instLabel)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(instructorComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(classLabel)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(classComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(scoreLabel)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(scoreComboBox, 0, 250, Short.MAX_VALUE))
                    .addGroup(formPanelLayout.createSequentialGroup()
                        .addComponent(feedbackLabel)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(feedbackField)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(submitRatingBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        formPanelLayout.setVerticalGroup(
            formPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(formPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(formPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(instLabel)
                    .addComponent(instructorComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(classLabel)
                    .addComponent(classComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(scoreLabel)
                    .addComponent(scoreComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(formPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(feedbackLabel)
                    .addComponent(feedbackField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(submitRatingBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        ratingsPanel.setBorder(javax.swing.BorderFactory.createTitledBorder("Instructor Overall Ratings"));

        summaryLabel.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        summaryLabel.setForeground(new java.awt.Color(148, 163, 184));
        summaryLabel.setText("Average Ratings: Loading...");

        searchLabel.setText("Filter Ratings:");

        refreshBtn.setText("Refresh");
        refreshBtn.addActionListener(this::refreshBtnActionPerformed);

        ratingsTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Rating ID", "Student", "Instructor", "Class Name", "Score", "Feedback", "Date"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(ratingsTable);

        javax.swing.GroupLayout ratingsPanelLayout = new javax.swing.GroupLayout(ratingsPanel);
        ratingsPanel.setLayout(ratingsPanelLayout);
        ratingsPanelLayout.setHorizontalGroup(
            ratingsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(ratingsPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(ratingsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 856, Short.MAX_VALUE)
                    .addGroup(ratingsPanelLayout.createSequentialGroup()
                        .addComponent(summaryLabel)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(searchLabel)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(searchField, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(refreshBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        ratingsPanelLayout.setVerticalGroup(
            ratingsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(ratingsPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(ratingsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(summaryLabel)
                    .addComponent(searchField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(searchLabel)
                    .addComponent(refreshBtn))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 195, Short.MAX_VALUE)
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
                    .addComponent(formPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(ratingsPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(headerPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(formPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(ratingsPanel, javax.swing.GroupLayout.DEFAULT_SIZE, 250, Short.MAX_VALUE)
                .addContainerGap())
        );
    }// </editor-fold>//GEN-END:initComponents

    private void submitRatingBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_submitRatingBtnActionPerformed
        if (instructorBookingsMap.isEmpty() || currentInstructorBookings.isEmpty()) {
            JOptionPane.showMessageDialog(this, "You can only rate instructors and classes with a paid booking.", "Not Eligible", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int classIndex = classComboBox.getSelectedIndex();
        if (classIndex < 0 || classIndex >= currentInstructorBookings.size()) {
            JOptionPane.showMessageDialog(this, "Please select an instructor and class session.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        ClassBooking selectedBooking = currentInstructorBookings.get(classIndex);

        String scoreSelection = (String) scoreComboBox.getSelectedItem();
        int score = 5;
        if (scoreSelection != null && scoreSelection.length() > 0) {
            try {
                score = Integer.parseInt(scoreSelection.substring(0, 1));
            } catch (NumberFormatException ignored) {}
        }
        String feedback = feedbackField.getText().trim();

        String username = Session.getInstance().getUsername();
        if (username == null || username.isBlank()) {
            username = "AlexM";
        }

        try {
            ratingManager.addRatingForBooking(username, selectedBooking.getBookingId(), score, feedback, bookingManager);
            JOptionPane.showMessageDialog(this, "Rating submitted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            feedbackField.setText("");
            loadRatingsTable();
        } catch (IllegalStateException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to submit rating: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_submitRatingBtnActionPerformed

    private void refreshBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_refreshBtnActionPerformed
        loadRatingsTable();
    }//GEN-LAST:event_refreshBtnActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JComboBox<String> classComboBox;
    private javax.swing.JLabel classLabel;
    private javax.swing.JTextField feedbackField;
    private javax.swing.JLabel feedbackLabel;
    private javax.swing.JPanel formPanel;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JLabel instLabel;
    private javax.swing.JComboBox<String> instructorComboBox;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JPanel ratingsPanel;
    private javax.swing.JTable ratingsTable;
    private javax.swing.JButton refreshBtn;
    private javax.swing.JComboBox<String> scoreComboBox;
    private javax.swing.JLabel scoreLabel;
    private javax.swing.JButton submitRatingBtn;
    private javax.swing.JLabel summaryLabel;
    private javax.swing.JTextField searchField;
    private javax.swing.JLabel searchLabel;
    private javax.swing.JLabel titleLabel;
    // End of variables declaration//GEN-END:variables
}
