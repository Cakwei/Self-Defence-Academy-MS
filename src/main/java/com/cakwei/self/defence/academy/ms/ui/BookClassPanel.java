package com.cakwei.self.defence.academy.ms.ui;

import com.cakwei.self.defence.academy.ms.ClassBooking;
import com.cakwei.self.defence.academy.ms.ClassSchedule;
import com.cakwei.self.defence.academy.ms.Session;
import com.cakwei.self.defence.academy.ms.managers.BookingManager;
import com.cakwei.self.defence.academy.ms.managers.ClassManager;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.io.IOException;
import java.util.List;

public class BookClassPanel extends javax.swing.JPanel {

    private final ClassManager classManager = new ClassManager();
    private final BookingManager bookingManager = new BookingManager();

    private DefaultTableModel availableClassesModel;
    private TableRowSorter<DefaultTableModel> availableClassesSorter;

    private DefaultTableModel myBookingsModel;
    private TableRowSorter<DefaultTableModel> myBookingsSorter;

    public BookClassPanel() {
        initComponents();
        setupTableModels();
        applyTheme();
        setupSearchListeners();
        loadAvailableClasses();
        loadMyBookings();
    }

    private void applyTheme() {
        setBackground(DojoTheme.CANVAS_BG);
        headerPanel.setBackground(DojoTheme.CANVAS_BG);

        // Card tab backgrounds
        availableClassesTab.setBackground(DojoTheme.CARD_BG);
        myBookingsTab.setBackground(DojoTheme.CARD_BG);
        jScrollPane1.getViewport().setBackground(DojoTheme.CARD_BG);
        jScrollPane2.getViewport().setBackground(DojoTheme.CARD_BG);
        jScrollPane1.setBorder(BorderFactory.createLineBorder(DojoTheme.CARD_BORDER, 1));
        jScrollPane2.setBorder(BorderFactory.createLineBorder(DojoTheme.CARD_BORDER, 1));

        // Tables styling
        DojoTheme.styleTable(availableClassesTable);
        DojoTheme.styleTable(myBookingsTable);
        availableClassesTable.getColumnModel().getColumn(8).setCellRenderer(new StatusBadgeRenderer());
        myBookingsTable.getColumnModel().getColumn(6).setCellRenderer(new StatusBadgeRenderer());

        // Buttons
        DojoTheme.stylePrimaryButton(bookClassBtn);
        DojoTheme.stylePrimaryButton(rescheduleBtn);
        DojoTheme.styleDangerButton(cancelBtn);
        DojoTheme.styleSecondaryButton(refreshClassesBtn);
        DojoTheme.styleSecondaryButton(refreshBookingsBtn);

        // Search inputs
        searchClassField.putClientProperty("JTextField.placeholderText", "Search classes...");
        searchBookingField.putClientProperty("JTextField.placeholderText", "Search bookings...");
    }

    private void setupTableModels() {
        availableClassesModel = (DefaultTableModel) availableClassesTable.getModel();
        availableClassesSorter = new TableRowSorter<>(availableClassesModel);
        availableClassesTable.setRowSorter(availableClassesSorter);
        availableClassesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        availableClassesTable.setRowHeight(28);

        myBookingsModel = (DefaultTableModel) myBookingsTable.getModel();
        myBookingsSorter = new TableRowSorter<>(myBookingsModel);
        myBookingsTable.setRowSorter(myBookingsSorter);
        myBookingsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        myBookingsTable.setRowHeight(28);
    }

    private void setupSearchListeners() {
        searchClassField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filterClasses(); }
            public void removeUpdate(DocumentEvent e) { filterClasses(); }
            public void changedUpdate(DocumentEvent e) { filterClasses(); }
        });

        searchBookingField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filterBookings(); }
            public void removeUpdate(DocumentEvent e) { filterBookings(); }
            public void changedUpdate(DocumentEvent e) { filterBookings(); }
        });
    }

    private void filterClasses() {
        String query = searchClassField.getText().trim();
        if (query.isEmpty()) {
            availableClassesSorter.setRowFilter(null);
        } else {
            availableClassesSorter.setRowFilter(RowFilter.regexFilter("(?i)" + query));
        }
    }

    private void filterBookings() {
        String query = searchBookingField.getText().trim();
        if (query.isEmpty()) {
            myBookingsSorter.setRowFilter(null);
        } else {
            myBookingsSorter.setRowFilter(RowFilter.regexFilter("(?i)" + query));
        }
    }

    public void loadAvailableClasses() {
        availableClassesModel.setRowCount(0);
        try {
            bookingManager.autoCancelExpiredUnpaidBookings(classManager);
            classManager.expirePastClasses();
            List<ClassSchedule> list = classManager.getAllClasses();
            for (ClassSchedule cs : list) {
                int enrolled = bookingManager.getEnrolledCount(cs.getClassId());
                classManager.syncClassStatus(cs.getClassId(), enrolled);
                String seats = enrolled + " / " + cs.getCapacity() + (enrolled >= cs.getCapacity() ? " (FULL)" : "");
                String status = (enrolled >= cs.getCapacity()) ? "FULL" : cs.getStatus();

                availableClassesModel.addRow(new Object[]{
                        cs.getClassId(),
                        cs.getClassName(),
                        cs.getDiscipline(),
                        cs.getInstructorName(),
                        cs.getScheduleDate(),
                        cs.getScheduleTime(),
                        String.format("%.2f", cs.getFee()),
                        seats,
                        status
                });
            }
            if (statValueLabel1 != null) {
                statValueLabel1.setText(String.valueOf(list.size()));
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Failed to load classes: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void loadMyBookings() {
        myBookingsModel.setRowCount(0);
        String username = Session.getInstance().getUsername();
        if (username == null || username.isBlank()) {
            username = "AlexM";
        }
        try {
            bookingManager.autoCancelExpiredUnpaidBookings(classManager);
            List<ClassBooking> list = bookingManager.getBookingsByStudent(username);
            int activeCount = 0;
            double totalFee = 0.0;
            for (ClassBooking cb : list) {
                if (!"CANCELLED".equalsIgnoreCase(cb.getStatus())) {
                    activeCount++;
                    totalFee += cb.getFee();
                }
                myBookingsModel.addRow(new Object[]{
                        cb.getBookingId(),
                        cb.getClassName(),
                        cb.getInstructorName(),
                        cb.getScheduleDate(),
                        cb.getScheduleTime(),
                        String.format("%.2f", cb.getFee()),
                        cb.getStatus(),
                        cb.getPaymentStatus(),
                        cb.getAttendanceStatus()
                });
            }
            if (statValueLabel2 != null) {
                statValueLabel2.setText(String.valueOf(activeCount));
            }
            if (statValueLabel4 != null) {
                statValueLabel4.setText("$" + String.format("%.2f", totalFee));
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Failed to load bookings: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        headerPanel = new javax.swing.JPanel();
        titleLabel = new javax.swing.JLabel();
        statsPanel = new javax.swing.JPanel();
        statsCard1 = new javax.swing.JPanel();
        statTitleLabel1 = new javax.swing.JLabel();
        statValueLabel1 = new javax.swing.JLabel();
        statSubLabel1 = new javax.swing.JLabel();
        statsCard2 = new javax.swing.JPanel();
        statTitleLabel2 = new javax.swing.JLabel();
        statValueLabel2 = new javax.swing.JLabel();
        statSubLabel2 = new javax.swing.JLabel();
        statsCard3 = new javax.swing.JPanel();
        statTitleLabel3 = new javax.swing.JLabel();
        statValueLabel3 = new javax.swing.JLabel();
        statSubLabel3 = new javax.swing.JLabel();
        statsCard4 = new javax.swing.JPanel();
        statTitleLabel4 = new javax.swing.JLabel();
        statValueLabel4 = new javax.swing.JLabel();
        statSubLabel4 = new javax.swing.JLabel();
        jTabbedPane1 = new javax.swing.JTabbedPane();
        availableClassesTab = new javax.swing.JPanel();
        bookClassBtn = new javax.swing.JButton();
        searchClassLabel = new javax.swing.JLabel();
        searchClassField = new javax.swing.JTextField();
        refreshClassesBtn = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        availableClassesTable = new javax.swing.JTable();
        myBookingsTab = new javax.swing.JPanel();
        rescheduleBtn = new javax.swing.JButton();
        cancelBtn = new javax.swing.JButton();
        searchBookingLabel = new javax.swing.JLabel();
        searchBookingField = new javax.swing.JTextField();
        refreshBookingsBtn = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        myBookingsTable = new javax.swing.JTable();

        headerPanel.setBackground(new java.awt.Color(241, 245, 249));

        titleLabel.setFont(new java.awt.Font("Helvetica Neue", 1, 26)); // NOI18N
        titleLabel.setForeground(new java.awt.Color(15, 23, 42));
        titleLabel.setText("Available Classes");

        statsPanel.setBackground(new java.awt.Color(241, 245, 249));
        statsPanel.setLayout(new java.awt.GridLayout(1, 4, 12, 0));

        statsCard1.setBackground(new java.awt.Color(255, 255, 255));
        statsCard1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));

        statTitleLabel1.setFont(new java.awt.Font("Helvetica Neue", 1, 10)); // NOI18N
        statTitleLabel1.setForeground(new java.awt.Color(100, 116, 139));
        statTitleLabel1.setText("AVAILABLE CLASSES");

        statValueLabel1.setFont(new java.awt.Font("Helvetica Neue", 1, 20)); // NOI18N
        statValueLabel1.setForeground(new java.awt.Color(15, 23, 42));
        statValueLabel1.setText("0");

        statSubLabel1.setFont(new java.awt.Font("Helvetica Neue", 0, 11)); // NOI18N
        statSubLabel1.setForeground(new java.awt.Color(71, 85, 105));
        statSubLabel1.setText("Updated live");

        javax.swing.GroupLayout statsCard1Layout = new javax.swing.GroupLayout(statsCard1);
        statsCard1.setLayout(statsCard1Layout);
        statsCard1Layout.setHorizontalGroup(
            statsCard1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(statsCard1Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(statsCard1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(statTitleLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(statValueLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(statSubLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(14, 14, 14))
        );
        statsCard1Layout.setVerticalGroup(
            statsCard1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(statsCard1Layout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(statTitleLabel1)
                .addGap(2, 2, 2)
                .addComponent(statValueLabel1)
                .addGap(2, 2, 2)
                .addComponent(statSubLabel1)
                .addGap(8, 8, 8))
        );

        statsPanel.add(statsCard1);

        statsCard2.setBackground(new java.awt.Color(255, 255, 255));
        statsCard2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));

        statTitleLabel2.setFont(new java.awt.Font("Helvetica Neue", 1, 10)); // NOI18N
        statTitleLabel2.setForeground(new java.awt.Color(100, 116, 139));
        statTitleLabel2.setText("MY BOOKINGS");

        statValueLabel2.setFont(new java.awt.Font("Helvetica Neue", 1, 20)); // NOI18N
        statValueLabel2.setForeground(new java.awt.Color(15, 23, 42));
        statValueLabel2.setText("0");

        statSubLabel2.setFont(new java.awt.Font("Helvetica Neue", 0, 11)); // NOI18N
        statSubLabel2.setForeground(new java.awt.Color(71, 85, 105));
        statSubLabel2.setText("Enrolled");

        javax.swing.GroupLayout statsCard2Layout = new javax.swing.GroupLayout(statsCard2);
        statsCard2.setLayout(statsCard2Layout);
        statsCard2Layout.setHorizontalGroup(
            statsCard2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(statsCard2Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(statsCard2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(statTitleLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(statValueLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(statSubLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(14, 14, 14))
        );
        statsCard2Layout.setVerticalGroup(
            statsCard2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(statsCard2Layout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(statTitleLabel2)
                .addGap(2, 2, 2)
                .addComponent(statValueLabel2)
                .addGap(2, 2, 2)
                .addComponent(statSubLabel2)
                .addGap(8, 8, 8))
        );

        statsPanel.add(statsCard2);

        statsCard3.setBackground(new java.awt.Color(255, 255, 255));
        statsCard3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));

        statTitleLabel3.setFont(new java.awt.Font("Helvetica Neue", 1, 10)); // NOI18N
        statTitleLabel3.setForeground(new java.awt.Color(100, 116, 139));
        statTitleLabel3.setText("ACADEMY STATUS");

        statValueLabel3.setFont(new java.awt.Font("Helvetica Neue", 1, 20)); // NOI18N
        statValueLabel3.setForeground(new java.awt.Color(15, 23, 42));
        statValueLabel3.setText("Open");

        statSubLabel3.setFont(new java.awt.Font("Helvetica Neue", 0, 11)); // NOI18N
        statSubLabel3.setForeground(new java.awt.Color(71, 85, 105));
        statSubLabel3.setText("Daily sessions");

        javax.swing.GroupLayout statsCard3Layout = new javax.swing.GroupLayout(statsCard3);
        statsCard3.setLayout(statsCard3Layout);
        statsCard3Layout.setHorizontalGroup(
            statsCard3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(statsCard3Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(statsCard3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(statTitleLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(statValueLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(statSubLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(14, 14, 14))
        );
        statsCard3Layout.setVerticalGroup(
            statsCard3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(statsCard3Layout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(statTitleLabel3)
                .addGap(2, 2, 2)
                .addComponent(statValueLabel3)
                .addGap(2, 2, 2)
                .addComponent(statSubLabel3)
                .addGap(8, 8, 8))
        );

        statsPanel.add(statsCard3);

        statsCard4.setBackground(new java.awt.Color(255, 255, 255));
        statsCard4.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));

        statTitleLabel4.setFont(new java.awt.Font("Helvetica Neue", 1, 10)); // NOI18N
        statTitleLabel4.setForeground(new java.awt.Color(100, 116, 139));
        statTitleLabel4.setText("TOTAL FEE");

        statValueLabel4.setFont(new java.awt.Font("Helvetica Neue", 1, 20)); // NOI18N
        statValueLabel4.setForeground(new java.awt.Color(15, 23, 42));
        statValueLabel4.setText("$0.00");

        statSubLabel4.setFont(new java.awt.Font("Helvetica Neue", 0, 11)); // NOI18N
        statSubLabel4.setForeground(new java.awt.Color(71, 85, 105));
        statSubLabel4.setText("Enrolled classes");

        javax.swing.GroupLayout statsCard4Layout = new javax.swing.GroupLayout(statsCard4);
        statsCard4.setLayout(statsCard4Layout);
        statsCard4Layout.setHorizontalGroup(
            statsCard4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(statsCard4Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(statsCard4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(statTitleLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(statValueLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(statSubLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(14, 14, 14))
        );
        statsCard4Layout.setVerticalGroup(
            statsCard4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(statsCard4Layout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(statTitleLabel4)
                .addGap(2, 2, 2)
                .addComponent(statValueLabel4)
                .addGap(2, 2, 2)
                .addComponent(statSubLabel4)
                .addGap(8, 8, 8))
        );

        statsPanel.add(statsCard4);

        javax.swing.GroupLayout headerPanelLayout = new javax.swing.GroupLayout(headerPanel);
        headerPanel.setLayout(headerPanelLayout);
        headerPanelLayout.setHorizontalGroup(
            headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(headerPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(titleLabel)
                    .addComponent(statsPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        headerPanelLayout.setVerticalGroup(
            headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(headerPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(titleLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(statsPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        bookClassBtn.setBackground(new java.awt.Color(79, 70, 229));
        bookClassBtn.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        bookClassBtn.setForeground(new java.awt.Color(255, 255, 255));
        bookClassBtn.setText("+ Book Class");
        bookClassBtn.addActionListener(this::bookClassBtnActionPerformed);

        searchClassLabel.setText("Search Classes:");

        refreshClassesBtn.setText("Refresh");
        refreshClassesBtn.addActionListener(this::refreshClassesBtnActionPerformed);

        availableClassesTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Class ID", "Class Name", "Discipline", "Instructor", "Date", "Time", "Fee ($)", "Seats (Enrolled/Max)", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(availableClassesTable);

        javax.swing.GroupLayout availableClassesTabLayout = new javax.swing.GroupLayout(availableClassesTab);
        availableClassesTab.setLayout(availableClassesTabLayout);
        availableClassesTabLayout.setHorizontalGroup(
            availableClassesTabLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(availableClassesTabLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(availableClassesTabLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 965, Short.MAX_VALUE)
                    .addGroup(availableClassesTabLayout.createSequentialGroup()
                        .addComponent(bookClassBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(searchClassLabel)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(searchClassField, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(refreshClassesBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        availableClassesTabLayout.setVerticalGroup(
            availableClassesTabLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(availableClassesTabLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(availableClassesTabLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(bookClassBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(searchClassField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(searchClassLabel)
                    .addComponent(refreshClassesBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 279, Short.MAX_VALUE)
                .addContainerGap())
        );

        jTabbedPane1.addTab("Available Classes", availableClassesTab);

        rescheduleBtn.setBackground(new java.awt.Color(79, 70, 229));
        rescheduleBtn.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        rescheduleBtn.setForeground(new java.awt.Color(255, 255, 255));
        rescheduleBtn.setText("Reschedule Class");
        rescheduleBtn.addActionListener(this::rescheduleBtnActionPerformed);

        cancelBtn.setBackground(new java.awt.Color(220, 38, 38));
        cancelBtn.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        cancelBtn.setForeground(new java.awt.Color(255, 255, 255));
        cancelBtn.setText("Cancel Booking");
        cancelBtn.addActionListener(this::cancelBtnActionPerformed);

        searchBookingLabel.setText("Search Bookings:");

        refreshBookingsBtn.setText("Refresh");
        refreshBookingsBtn.addActionListener(this::refreshBookingsBtnActionPerformed);

        myBookingsTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Booking ID", "Class Name", "Instructor", "Date", "Time", "Fee ($)", "Status", "Payment", "Attendance"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane2.setViewportView(myBookingsTable);

        javax.swing.GroupLayout myBookingsTabLayout = new javax.swing.GroupLayout(myBookingsTab);
        myBookingsTab.setLayout(myBookingsTabLayout);
        myBookingsTabLayout.setHorizontalGroup(
            myBookingsTabLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(myBookingsTabLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(myBookingsTabLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 965, Short.MAX_VALUE)
                    .addGroup(myBookingsTabLayout.createSequentialGroup()
                        .addComponent(rescheduleBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cancelBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(searchBookingLabel)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(searchBookingField, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(refreshBookingsBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        myBookingsTabLayout.setVerticalGroup(
            myBookingsTabLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(myBookingsTabLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(myBookingsTabLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(rescheduleBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cancelBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(searchBookingField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(searchBookingLabel)
                    .addComponent(refreshBookingsBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 279, Short.MAX_VALUE)
                .addContainerGap())
        );

        jTabbedPane1.addTab("My Bookings", myBookingsTab);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(headerPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jTabbedPane1)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(headerPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jTabbedPane1))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void refreshClassesBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_refreshClassesBtnActionPerformed
        loadAvailableClasses();
        loadMyBookings();
    }//GEN-LAST:event_refreshClassesBtnActionPerformed

    private void refreshBookingsBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_refreshBookingsBtnActionPerformed
        loadAvailableClasses();
        loadMyBookings();
    }//GEN-LAST:event_refreshBookingsBtnActionPerformed

    private void bookClassBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bookClassBtnActionPerformed
        int selectedRow = availableClassesTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a class from the table to book.", "Notice", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = availableClassesTable.convertRowIndexToModel(selectedRow);
        String classId = (String) availableClassesModel.getValueAt(modelRow, 0);

        try {
            ClassSchedule cs = classManager.getClassById(classId);
            if (cs == null) {
                JOptionPane.showMessageDialog(this, "Selected class not found.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int enrolled = bookingManager.getEnrolledCount(cs.getClassId());
            if (enrolled >= cs.getCapacity() || "FULL".equalsIgnoreCase(cs.getStatus())) {
                JOptionPane.showMessageDialog(this,
                        "This class is fully booked (" + cs.getCapacity() + "/" + cs.getCapacity() + " seats taken). Please choose an alternate class.",
                        "Class Full", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (!"AVAILABLE".equalsIgnoreCase(cs.getStatus())) {
                JOptionPane.showMessageDialog(this, "This class is currently not available for booking.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String username = Session.getInstance().getUsername();
            if (username == null || username.isBlank()) {
                username = "AlexM";
            }

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Confirm booking for: " + cs.getClassName() + "\nDate: " + cs.getScheduleDate() + " (" + cs.getScheduleTime() + ")\nFee: $" + String.format("%.2f", cs.getFee()),
                    "Confirm Booking",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );

            if (confirm == JOptionPane.YES_OPTION) {
                ClassBooking booking = bookingManager.bookClass(username, cs);
                JOptionPane.showMessageDialog(this, "Class booked successfully! Booking ID: " + booking.getBookingId(), "Success", JOptionPane.INFORMATION_MESSAGE);
                loadAvailableClasses();
                loadMyBookings();
            }

        } catch (IllegalArgumentException | IOException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Booking Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_bookClassBtnActionPerformed

    private void rescheduleBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rescheduleBtnActionPerformed
        int selectedRow = myBookingsTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a booking from 'My Bookings' to reschedule.", "Notice", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = myBookingsTable.convertRowIndexToModel(selectedRow);
        String bookingId = (String) myBookingsModel.getValueAt(modelRow, 0);
        String status = (String) myBookingsModel.getValueAt(modelRow, 6);

        if ("CANCELLED".equalsIgnoreCase(status)) {
            JOptionPane.showMessageDialog(this, "Cannot reschedule a cancelled booking.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            ClassBooking currentBooking = bookingManager.getBookingById(bookingId);
            if (currentBooking == null) {
                JOptionPane.showMessageDialog(this, "Booking not found.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            List<ClassSchedule> availableClasses = classManager.getAvailableClasses();
            if (availableClasses.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No available classes to reschedule to.", "Information", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            String[] classOptions = new String[availableClasses.size()];
            for (int i = 0; i < availableClasses.size(); i++) {
                ClassSchedule cs = availableClasses.get(i);
                classOptions[i] = cs.getClassId() + " - " + cs.getClassName()
                        + " (" + cs.getScheduleDate() + " " + cs.getScheduleTime() + ") - $"
                        + String.format("%.2f", cs.getFee());
            }

            String selection = (String) JOptionPane.showInputDialog(
                    this,
                    "Select a new class schedule:",
                    "Reschedule Class",
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    classOptions,
                    classOptions[0]
            );

            if (selection != null) {
                String newClassId = selection.split(" - ")[0].trim();
                ClassSchedule newClass = classManager.getClassById(newClassId);
                if (newClass != null) {
                    boolean isPaid = "PAID".equalsIgnoreCase(currentBooking.getPaymentStatus());
                    double currentFee = currentBooking.getFee();
                    double newFee = newClass.getFee();

                    if (isPaid && newFee > currentFee) {
                        double remaining = newFee - currentFee;
                        int confirm = JOptionPane.showConfirmDialog(
                                this,
                                String.format(
                                        "The selected class costs $%.2f, which is $%.2f more than your paid booking ($%.2f).\n\n"
                                        + "Rescheduling will update this booking to UNPAID with a remaining balance of $%.2f to pay.\n\n"
                                        + "Do you want to proceed?",
                                        newFee, remaining, currentFee, remaining
                                ),
                                "Additional Payment Required",
                                JOptionPane.YES_NO_OPTION,
                                JOptionPane.WARNING_MESSAGE
                        );
                        if (confirm != JOptionPane.YES_OPTION) {
                            return;
                        }
                    } else if (isPaid && newFee < currentFee) {
                        double difference = currentFee - newFee;
                        int confirm = JOptionPane.showConfirmDialog(
                                this,
                                String.format(
                                        "The selected class costs $%.2f, which is $%.2f cheaper than your paid booking ($%.2f).\n\n"
                                        + "Please note that refunds are not immediate and must be processed in person at the academy.\n\n"
                                        + "Do you want to proceed with rescheduling?",
                                        newFee, difference, currentFee
                                ),
                                "Refund Notice",
                                JOptionPane.YES_NO_OPTION,
                                JOptionPane.INFORMATION_MESSAGE
                        );
                        if (confirm != JOptionPane.YES_OPTION) {
                            return;
                        }
                    }

                    bookingManager.rescheduleBooking(bookingId, newClass);
                    if (isPaid && newFee > currentFee) {
                        double remaining = newFee - currentFee;
                        JOptionPane.showMessageDialog(
                                this,
                                String.format("Booking rescheduled! Please pay the remaining balance of $%.2f in the Payments tab.", remaining),
                                "Success",
                                JOptionPane.INFORMATION_MESSAGE
                        );
                    } else if (isPaid && newFee < currentFee) {
                        double difference = currentFee - newFee;
                        JOptionPane.showMessageDialog(
                                this,
                                String.format("Booking rescheduled! Please visit the academy in person for your $%.2f refund.", difference),
                                "Success",
                                JOptionPane.INFORMATION_MESSAGE
                        );
                    } else {
                        JOptionPane.showMessageDialog(this, "Booking rescheduled successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    }
                    loadMyBookings();
                    loadAvailableClasses();
                }
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to reschedule: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_rescheduleBtnActionPerformed

    private void cancelBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cancelBtnActionPerformed
        int selectedRow = myBookingsTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a booking to cancel.", "Notice", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = myBookingsTable.convertRowIndexToModel(selectedRow);
        String bookingId = (String) myBookingsModel.getValueAt(modelRow, 0);
        String status = (String) myBookingsModel.getValueAt(modelRow, 6);

        if ("CANCELLED".equalsIgnoreCase(status)) {
            JOptionPane.showMessageDialog(this, "This booking is already cancelled.", "Notice", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String confirmMsg = "Are you sure you want to cancel booking " + bookingId + "?";
        try {
            for (ClassBooking cb : bookingManager.getAllBookings()) {
                if (bookingId.equalsIgnoreCase(cb.getBookingId()) && "PAID".equalsIgnoreCase(cb.getPaymentStatus())) {
                    confirmMsg += "\n\nNote: This booking is already marked PAID. Cancelling will not automatically issue a refund.";
                    break;
                }
            }
        } catch (IOException ignored) {}

        int confirm = JOptionPane.showConfirmDialog(
                this,
                confirmMsg,
                "Confirm Cancellation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                bookingManager.cancelBooking(bookingId);
                JOptionPane.showMessageDialog(this, "Booking cancelled successfully.", "Cancelled", JOptionPane.INFORMATION_MESSAGE);
                loadMyBookings();
                loadAvailableClasses();
            } catch (IllegalStateException | IOException ex) {
                JOptionPane.showMessageDialog(this, "Failed to cancel booking: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_cancelBtnActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel availableClassesTab;
    private javax.swing.JTable availableClassesTable;
    private javax.swing.JButton bookClassBtn;
    private javax.swing.JButton cancelBtn;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JPanel myBookingsTab;
    private javax.swing.JTable myBookingsTable;
    private javax.swing.JButton refreshBookingsBtn;
    private javax.swing.JButton refreshClassesBtn;
    private javax.swing.JButton rescheduleBtn;
    private javax.swing.JTextField searchBookingField;
    private javax.swing.JLabel searchBookingLabel;
    private javax.swing.JTextField searchClassField;
    private javax.swing.JLabel searchClassLabel;
    private javax.swing.JLabel statSubLabel1;
    private javax.swing.JLabel statSubLabel2;
    private javax.swing.JLabel statSubLabel3;
    private javax.swing.JLabel statSubLabel4;
    private javax.swing.JLabel statTitleLabel1;
    private javax.swing.JLabel statTitleLabel2;
    private javax.swing.JLabel statTitleLabel3;
    private javax.swing.JLabel statTitleLabel4;
    private javax.swing.JLabel statValueLabel1;
    private javax.swing.JLabel statValueLabel2;
    private javax.swing.JLabel statValueLabel3;
    private javax.swing.JLabel statValueLabel4;
    private javax.swing.JPanel statsCard1;
    private javax.swing.JPanel statsCard2;
    private javax.swing.JPanel statsCard3;
    private javax.swing.JPanel statsCard4;
    private javax.swing.JPanel statsPanel;
    private javax.swing.JLabel titleLabel;
    // End of variables declaration//GEN-END:variables
}
