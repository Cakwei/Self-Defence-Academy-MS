/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package com.cakwei.self.defence.academy.ms.ui;

import com.cakwei.self.defence.academy.ms.Session;

/**
 *
 * @author cakwei
 */
public class StudentDashboard extends javax.swing.JPanel {

    /**
     * Creates new form AdminDashboard2
     */
    public StudentDashboard() {
        initComponents();
        applyTheme();
        showContentPanel(new BookClassPanel());
    }

    private void applyTheme() {
        jPanel2.setBackground(DojoTheme.CANVAS_BG);
        jPanel4.setBackground(DojoTheme.CANVAS_BG);
        jPanel1.setBackground(DojoTheme.SIDEBAR_BG);
        jPanel3.setBackground(DojoTheme.CARD_BG);
        jPanel3.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, DojoTheme.CARD_BORDER));

        // Sign out button
        signOutBtn.setBackground(new java.awt.Color(254, 242, 242));
        signOutBtn.setForeground(new java.awt.Color(220, 38, 38));
        signOutBtn.setFont(new java.awt.Font("Helvetica Neue", java.awt.Font.BOLD, 12));
        signOutBtn.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 16, 6, 16));
        // signOutBtn.putClientProperty("FlatLaf.style", "arc: 8");
        signOutBtn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        // User header panel
        userHeaderPanel.setBackground(DojoTheme.SIDEBAR_BG);
        userHeaderPanel.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        updateUserHeader();

        addHierarchyListener(evt -> {
            if ((evt.getChangeFlags() & java.awt.event.HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing()) {
                updateUserHeader();
                showContentPanel(new BookClassPanel());
                setActiveNav(manageAdminBtn);
            }
        });

        // Nav buttons cursor & styling
        manageAdminBtn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        revenueReportBtn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        staffReportBtn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        initUnpaidAlertBanner();
        setActiveNav(manageAdminBtn);
    }

    private javax.swing.JLabel unpaidAlertLabel;

    private void initUnpaidAlertBanner() {
        unpaidAlertLabel = new javax.swing.JLabel();
        unpaidAlertLabel.setFont(new java.awt.Font("Helvetica Neue", java.awt.Font.BOLD, 12));
        unpaidAlertLabel.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 16, 0, 12));
        jPanel3.setLayout(new java.awt.BorderLayout());
        signOutBtn.setPreferredSize(new java.awt.Dimension(150, 64));
        jPanel3.add(unpaidAlertLabel, java.awt.BorderLayout.WEST);
        jPanel3.add(signOutBtn, java.awt.BorderLayout.EAST);
        refreshUnpaidAlertBanner();
    }

    private void refreshUnpaidAlertBanner() {
        if (unpaidAlertLabel == null) return;
        try {
            String username = Session.getInstance().getUsername();
            if (username == null || username.isBlank()) {
                unpaidAlertLabel.setText("");
                return;
            }
            int unpaid = 0;
            for (com.cakwei.self.defence.academy.ms.ClassBooking b
                    : new com.cakwei.self.defence.academy.ms.managers.BookingManager().getBookingsByStudent(username)) {
                if (!"CANCELLED".equalsIgnoreCase(b.getStatus()) && !"PAID".equalsIgnoreCase(b.getPaymentStatus())) {
                    unpaid++;
                }
            }
            if (unpaid > 0) {
                unpaidAlertLabel.setForeground(new java.awt.Color(180, 83, 9));
                unpaidAlertLabel.setText("Reminder: You have " + unpaid + " unpaid booking(s) — visit Manage Payments");
            } else {
                unpaidAlertLabel.setForeground(new java.awt.Color(21, 128, 61));
                unpaidAlertLabel.setText("All active class bookings are paid");
            }
        } catch (Exception ex) {
            unpaidAlertLabel.setText("");
        }
    }

    private void updateUserHeader() {
        String username = Session.getInstance().getUsername();
        String displayUser = (username != null && !username.isBlank()) ? "Student • " + username : "Student";
        headerUserLabel.setText(displayUser);
    }

    private void setActiveNav(javax.swing.JButton activeBtn) {
        javax.swing.JButton[] allBtns = {manageAdminBtn, revenueReportBtn, staffReportBtn};
        for (javax.swing.JButton b : allBtns) {
            if (b == activeBtn) {
                b.setBackground(DojoTheme.SIDEBAR_ACTIVE);
                b.setForeground(DojoTheme.SIDEBAR_TEXT_WHITE);
                b.setFont(new java.awt.Font("Helvetica Neue", java.awt.Font.BOLD, 13));
                b.putClientProperty("FlatLaf.style", "arc: 8");
            } else {
                b.setBackground(DojoTheme.SIDEBAR_BG);
                b.setForeground(DojoTheme.SIDEBAR_TEXT_MUTED);
                b.setFont(new java.awt.Font("Helvetica Neue", java.awt.Font.PLAIN, 13));
                b.putClientProperty("FlatLaf.style", "arc: 0");
            }
        }
    }

    private void openProfileDialog() {
        java.awt.Window parentWindow = javax.swing.SwingUtilities.getWindowAncestor(this);
        ProfileDialog dialog;
        if (parentWindow instanceof java.awt.Frame frame) {
            dialog = new ProfileDialog(frame, true);
        } else {
            dialog = new ProfileDialog(null, true);
        }
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    public void showContentPanel(javax.swing.JPanel panel) {
        refreshUnpaidAlertBanner();
        jPanel4.removeAll();
        jPanel4.setLayout(new java.awt.BorderLayout());
        jPanel4.add(panel, java.awt.BorderLayout.CENTER);
        jPanel4.revalidate();
        jPanel4.repaint();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel2 = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        userHeaderPanel = new javax.swing.JPanel();
        headerIconLabel = new javax.swing.JLabel();
        headerTitleLabel = new javax.swing.JLabel();
        headerUserLabel = new javax.swing.JLabel();
        revenueReportBtn = new javax.swing.JButton();
        staffReportBtn = new javax.swing.JButton();
        manageAdminBtn = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        signOutBtn = new javax.swing.JButton();
        jPanel4 = new javax.swing.JPanel();

        jPanel2.setBackground(new java.awt.Color(241, 245, 249));

        jPanel1.setBackground(new java.awt.Color(30, 41, 59));
        jPanel1.setForeground(new java.awt.Color(248, 250, 252));

        userHeaderPanel.setBackground(new java.awt.Color(30, 41, 59));
        userHeaderPanel.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        userHeaderPanel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                userHeaderPanelMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                userHeaderPanelMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                userHeaderPanelMouseExited(evt);
            }
        });

        headerIconLabel.setFont(new java.awt.Font("Helvetica Neue", 0, 20)); // NOI18N
        headerIconLabel.setForeground(new java.awt.Color(255, 255, 255));
        headerIconLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        headerIconLabel.setText("🥋");

        headerTitleLabel.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        headerTitleLabel.setForeground(new java.awt.Color(255, 255, 255));
        headerTitleLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        headerTitleLabel.setText("SDA ACADEMY");

        headerUserLabel.setFont(new java.awt.Font("Helvetica Neue", 0, 11)); // NOI18N
        headerUserLabel.setForeground(new java.awt.Color(148, 163, 184));
        headerUserLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        headerUserLabel.setText("Student");

        javax.swing.GroupLayout userHeaderPanelLayout = new javax.swing.GroupLayout(userHeaderPanel);
        userHeaderPanel.setLayout(userHeaderPanelLayout);
        userHeaderPanelLayout.setHorizontalGroup(
            userHeaderPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(userHeaderPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(userHeaderPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(headerIconLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(headerTitleLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(headerUserLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        userHeaderPanelLayout.setVerticalGroup(
            userHeaderPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(userHeaderPanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(headerIconLabel)
                .addGap(4, 4, 4)
                .addComponent(headerTitleLabel)
                .addGap(2, 2, 2)
                .addComponent(headerUserLabel)
                .addGap(12, 12, 12))
        );

        revenueReportBtn.setBackground(new java.awt.Color(30, 41, 59));
        revenueReportBtn.setFont(new java.awt.Font("Helvetica Neue", 0, 14)); // NOI18N
        revenueReportBtn.setForeground(new java.awt.Color(241, 245, 249));
        revenueReportBtn.setText("Manage Payment");
        revenueReportBtn.setBorder(null);
        revenueReportBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                revenueReportBtnMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                revenueReportBtnMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                revenueReportBtnMouseExited(evt);
            }
        });
        revenueReportBtn.addActionListener(this::revenueReportBtnActionPerformed);

        staffReportBtn.setBackground(new java.awt.Color(30, 41, 59));
        staffReportBtn.setFont(new java.awt.Font("Helvetica Neue", 0, 14)); // NOI18N
        staffReportBtn.setForeground(new java.awt.Color(241, 245, 249));
        staffReportBtn.setText("Instructor Rating");
        staffReportBtn.setBorder(null);
        staffReportBtn.setOpaque(true);
        staffReportBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                staffReportBtnMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                staffReportBtnMouseExited(evt);
            }
        });
        staffReportBtn.addActionListener(this::staffReportBtnActionPerformed);

        manageAdminBtn.setBackground(new java.awt.Color(30, 41, 59));
        manageAdminBtn.setFont(new java.awt.Font("Helvetica Neue", 0, 14)); // NOI18N
        manageAdminBtn.setForeground(new java.awt.Color(241, 245, 249));
        manageAdminBtn.setText("Book Classes");
        manageAdminBtn.setBorder(null);
        manageAdminBtn.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        manageAdminBtn.setOpaque(true);
        manageAdminBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                manageAdminBtnMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                manageAdminBtnMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                manageAdminBtnMouseExited(evt);
            }
        });
        manageAdminBtn.addActionListener(this::manageAdminBtnActionPerformed);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(userHeaderPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(manageAdminBtn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(revenueReportBtn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(staffReportBtn, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 184, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(userHeaderPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(manageAdminBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(revenueReportBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(staffReportBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0))
        );

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));

        signOutBtn.setBackground(new java.awt.Color(30, 41, 59));
        signOutBtn.setForeground(new java.awt.Color(255, 0, 51));
        signOutBtn.setText("Sign Out");
        signOutBtn.setBorder(null);
        signOutBtn.setOpaque(true);
        signOutBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                signOutBtnMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                signOutBtnMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                signOutBtnMouseExited(evt);
            }
        });
        signOutBtn.addActionListener(this::signOutBtnActionPerformed);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(signOutBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(signOutBtn, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 64, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 718, Short.MAX_VALUE)
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents

    private void userHeaderPanelMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_userHeaderPanelMouseClicked
        openProfileDialog();
    }//GEN-LAST:event_userHeaderPanelMouseClicked

    private void userHeaderPanelMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_userHeaderPanelMouseEntered
        userHeaderPanel.setBackground(DojoTheme.SIDEBAR_HOVER);
    }//GEN-LAST:event_userHeaderPanelMouseEntered

    private void userHeaderPanelMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_userHeaderPanelMouseExited
        userHeaderPanel.setBackground(DojoTheme.SIDEBAR_BG);
    }//GEN-LAST:event_userHeaderPanelMouseExited

    private void revenueReportBtnMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_revenueReportBtnMouseClicked
        setActiveNav(revenueReportBtn);
        showContentPanel(new ManagePaymentPanel());
    }//GEN-LAST:event_revenueReportBtnMouseClicked

    private void revenueReportBtnMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_revenueReportBtnMouseEntered
        if (revenueReportBtn.getBackground() != DojoTheme.SIDEBAR_ACTIVE) {
            revenueReportBtn.setBackground(DojoTheme.SIDEBAR_HOVER);
            revenueReportBtn.setForeground(DojoTheme.SIDEBAR_TEXT_WHITE);
        }
    }//GEN-LAST:event_revenueReportBtnMouseEntered

    private void revenueReportBtnMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_revenueReportBtnMouseExited
        if (revenueReportBtn.getBackground() != DojoTheme.SIDEBAR_ACTIVE) {
            revenueReportBtn.setBackground(DojoTheme.SIDEBAR_BG);
            revenueReportBtn.setForeground(DojoTheme.SIDEBAR_TEXT_MUTED);
        }
    }//GEN-LAST:event_revenueReportBtnMouseExited

    private void revenueReportBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_revenueReportBtnActionPerformed
        setActiveNav(revenueReportBtn);
        showContentPanel(new ManagePaymentPanel());
    }//GEN-LAST:event_revenueReportBtnActionPerformed

    private void staffReportBtnMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_staffReportBtnMouseEntered
        if (staffReportBtn.getBackground() != DojoTheme.SIDEBAR_ACTIVE) {
            staffReportBtn.setBackground(DojoTheme.SIDEBAR_HOVER);
            staffReportBtn.setForeground(DojoTheme.SIDEBAR_TEXT_WHITE);
        }
    }//GEN-LAST:event_staffReportBtnMouseEntered

    private void staffReportBtnMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_staffReportBtnMouseExited
        if (staffReportBtn.getBackground() != DojoTheme.SIDEBAR_ACTIVE) {
            staffReportBtn.setBackground(DojoTheme.SIDEBAR_BG);
            staffReportBtn.setForeground(DojoTheme.SIDEBAR_TEXT_MUTED);
        }
    }//GEN-LAST:event_staffReportBtnMouseExited

    private void staffReportBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_staffReportBtnActionPerformed
        setActiveNav(staffReportBtn);
        showContentPanel(new InstructorRatingPanel());
    }//GEN-LAST:event_staffReportBtnActionPerformed

    private void manageAdminBtnMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_manageAdminBtnMouseClicked
        setActiveNav(manageAdminBtn);
        showContentPanel(new BookClassPanel());
    }//GEN-LAST:event_manageAdminBtnMouseClicked

    private void manageAdminBtnMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_manageAdminBtnMouseEntered
        if (manageAdminBtn.getBackground() != DojoTheme.SIDEBAR_ACTIVE) {
            manageAdminBtn.setBackground(DojoTheme.SIDEBAR_HOVER);
            manageAdminBtn.setForeground(DojoTheme.SIDEBAR_TEXT_WHITE);
        }
    }//GEN-LAST:event_manageAdminBtnMouseEntered

    private void manageAdminBtnMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_manageAdminBtnMouseExited
        if (manageAdminBtn.getBackground() != DojoTheme.SIDEBAR_ACTIVE) {
            manageAdminBtn.setBackground(DojoTheme.SIDEBAR_BG);
            manageAdminBtn.setForeground(DojoTheme.SIDEBAR_TEXT_MUTED);
        }
    }//GEN-LAST:event_manageAdminBtnMouseExited

    private void manageAdminBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_manageAdminBtnActionPerformed
        setActiveNav(manageAdminBtn);
        showContentPanel(new BookClassPanel());
    }//GEN-LAST:event_manageAdminBtnActionPerformed

    private void signOutBtnMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_signOutBtnMouseEntered
        signOutBtn.setBackground(new java.awt.Color(254, 226, 226));
    }//GEN-LAST:event_signOutBtnMouseEntered

    private void signOutBtnMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_signOutBtnMouseExited
        signOutBtn.setBackground(new java.awt.Color(254, 242, 242));
    }//GEN-LAST:event_signOutBtnMouseExited

    private void signOutBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_signOutBtnActionPerformed
        // TODO add your handling code here:

    }//GEN-LAST:event_signOutBtnActionPerformed

    private void signOutBtnMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_signOutBtnMouseClicked
        // TODO add your handling code here:
        Session.getInstance().logOut();
    }//GEN-LAST:event_signOutBtnMouseClicked


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel headerIconLabel;
    private javax.swing.JLabel headerTitleLabel;
    private javax.swing.JLabel headerUserLabel;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JButton manageAdminBtn;
    private javax.swing.JButton revenueReportBtn;
    private javax.swing.JButton signOutBtn;
    private javax.swing.JButton staffReportBtn;
    private javax.swing.JPanel userHeaderPanel;
    // End of variables declaration//GEN-END:variables
}
