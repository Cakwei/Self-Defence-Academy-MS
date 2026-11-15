package com.cakwei.self.defence.academy.ms.ui;

import java.awt.BorderLayout;

/**
 * Dashboard for Attendance Officers.
 */
public class AttendanceOfficerDashboard extends javax.swing.JPanel {

    public AttendanceOfficerDashboard() {
        initComponents();
        applyTheme();
        showContentPanel(new MarkAttendancePanel());
    }

    private void applyTheme() {
        jPanel2.setBackground(DojoTheme.CANVAS_BG);
        contentChangingPanel.setBackground(DojoTheme.CANVAS_BG);
        jPanel1.setBackground(DojoTheme.SIDEBAR_BG);
        jPanel3.setBackground(DojoTheme.CARD_BG);
        jPanel3.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, DojoTheme.CARD_BORDER));

        signOutBtn.setBackground(new java.awt.Color(254, 242, 242));
        signOutBtn.setForeground(new java.awt.Color(220, 38, 38));
        signOutBtn.setFont(new java.awt.Font("Helvetica Neue", java.awt.Font.BOLD, 12));
        signOutBtn.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 16, 6, 16));
        signOutBtn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        userHeaderPanel.setBackground(DojoTheme.SIDEBAR_BG);
        userHeaderPanel.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        updateUserHeader();

        addHierarchyListener(evt -> {
            if ((evt.getChangeFlags() & java.awt.event.HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing()) {
                updateUserHeader();
            }
        });

        markAttendanceBtn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        attendanceReportBtn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        setActiveNav(markAttendanceBtn);
    }

    private void updateUserHeader() {
        String username = com.cakwei.self.defence.academy.ms.Session.getInstance().getUsername();
        String displayUser = (username != null && !username.isBlank()) ? username : "Officer";
        headerUserLabel.setText("Attendance • " + displayUser);
    }

    private void setActiveNav(javax.swing.JButton activeBtn) {
        javax.swing.JButton[] allBtns = {markAttendanceBtn, attendanceReportBtn};
        for (javax.swing.JButton b : allBtns) {
            if (b == activeBtn) {
                b.setBackground(DojoTheme.SIDEBAR_ACTIVE);
                b.setForeground(DojoTheme.SIDEBAR_TEXT_WHITE);
                b.setFont(new java.awt.Font("Helvetica Neue", java.awt.Font.BOLD, 13));
            } else {
                b.setBackground(DojoTheme.SIDEBAR_BG);
                b.setForeground(DojoTheme.SIDEBAR_TEXT_MUTED);
                b.setFont(new java.awt.Font("Helvetica Neue", java.awt.Font.PLAIN, 13));
            }
        }
    }

    public void showContentPanel(javax.swing.JPanel panel) {
        contentChangingPanel.removeAll();
        contentChangingPanel.setLayout(new BorderLayout());
        contentChangingPanel.add(panel, BorderLayout.CENTER);
        contentChangingPanel.revalidate();
        contentChangingPanel.repaint();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel2 = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        userHeaderPanel = new javax.swing.JPanel();
        headerIconLabel = new javax.swing.JLabel();
        headerTitleLabel = new javax.swing.JLabel();
        headerUserLabel = new javax.swing.JLabel();
        markAttendanceBtn = new javax.swing.JButton();
        attendanceReportBtn = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        signOutBtn = new javax.swing.JButton();
        contentChangingPanel = new javax.swing.JPanel();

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
        headerUserLabel.setText("Attendance Officer");

        javax.swing.GroupLayout userHeaderPanelLayout = new javax.swing.GroupLayout(userHeaderPanel);
        userHeaderPanel.setLayout(userHeaderPanelLayout);
        userHeaderPanelLayout.setHorizontalGroup(
            userHeaderPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(userHeaderPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(userHeaderPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(headerIconLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(headerTitleLabel, javax.swing.GroupLayout.DEFAULT_SIZE, 172, Short.MAX_VALUE)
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

        markAttendanceBtn.setBackground(new java.awt.Color(30, 41, 59));
        markAttendanceBtn.setFont(new java.awt.Font("Helvetica Neue", 0, 14)); // NOI18N
        markAttendanceBtn.setForeground(new java.awt.Color(241, 245, 249));
        markAttendanceBtn.setText("Mark Attendance");
        markAttendanceBtn.setBorder(null);
        markAttendanceBtn.setOpaque(true);
        markAttendanceBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                markAttendanceBtnMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                markAttendanceBtnMouseExited(evt);
            }
        });
        markAttendanceBtn.addActionListener(this::markAttendanceBtnActionPerformed);

        attendanceReportBtn.setBackground(new java.awt.Color(30, 41, 59));
        attendanceReportBtn.setFont(new java.awt.Font("Helvetica Neue", 0, 14)); // NOI18N
        attendanceReportBtn.setForeground(new java.awt.Color(241, 245, 249));
        attendanceReportBtn.setText("Attendance Report");
        attendanceReportBtn.setBorder(null);
        attendanceReportBtn.setOpaque(true);
        attendanceReportBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                attendanceReportBtnMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                attendanceReportBtnMouseExited(evt);
            }
        });
        attendanceReportBtn.addActionListener(this::attendanceReportBtnActionPerformed);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(userHeaderPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(markAttendanceBtn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(attendanceReportBtn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(userHeaderPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(markAttendanceBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(attendanceReportBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));

        signOutBtn.setBackground(new java.awt.Color(254, 242, 242));
        signOutBtn.setForeground(new java.awt.Color(220, 38, 38));
        signOutBtn.setText("Sign Out");
        signOutBtn.setBorder(null);
        signOutBtn.setOpaque(true);
        signOutBtn.addMouseListener(new java.awt.event.MouseAdapter() {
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
            .addComponent(signOutBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 64, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        contentChangingPanel.setBackground(new java.awt.Color(241, 245, 249));
        contentChangingPanel.setLayout(new java.awt.BorderLayout());

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(contentChangingPanel, javax.swing.GroupLayout.DEFAULT_SIZE, 910, Short.MAX_VALUE)))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(contentChangingPanel, javax.swing.GroupLayout.DEFAULT_SIZE, 718, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents

    private void userHeaderPanelMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_userHeaderPanelMouseClicked
        java.awt.Window parentWindow = javax.swing.SwingUtilities.getWindowAncestor(this);
        ProfileDialog dialog = (parentWindow instanceof java.awt.Frame frame)
                ? new ProfileDialog(frame, true)
                : new ProfileDialog(null, true);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }//GEN-LAST:event_userHeaderPanelMouseClicked

    private void userHeaderPanelMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_userHeaderPanelMouseEntered
        userHeaderPanel.setBackground(DojoTheme.SIDEBAR_HOVER);
    }//GEN-LAST:event_userHeaderPanelMouseEntered

    private void userHeaderPanelMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_userHeaderPanelMouseExited
        userHeaderPanel.setBackground(DojoTheme.SIDEBAR_BG);
    }//GEN-LAST:event_userHeaderPanelMouseExited

    private void markAttendanceBtnMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_markAttendanceBtnMouseEntered
        if (markAttendanceBtn.getBackground() != DojoTheme.SIDEBAR_ACTIVE) {
            markAttendanceBtn.setBackground(DojoTheme.SIDEBAR_HOVER);
            markAttendanceBtn.setForeground(DojoTheme.SIDEBAR_TEXT_WHITE);
        }
    }//GEN-LAST:event_markAttendanceBtnMouseEntered

    private void markAttendanceBtnMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_markAttendanceBtnMouseExited
        if (markAttendanceBtn.getBackground() != DojoTheme.SIDEBAR_ACTIVE) {
            markAttendanceBtn.setBackground(DojoTheme.SIDEBAR_BG);
            markAttendanceBtn.setForeground(DojoTheme.SIDEBAR_TEXT_MUTED);
        }
    }//GEN-LAST:event_markAttendanceBtnMouseExited

    private void markAttendanceBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_markAttendanceBtnActionPerformed
        setActiveNav(markAttendanceBtn);
        showContentPanel(new MarkAttendancePanel());
    }//GEN-LAST:event_markAttendanceBtnActionPerformed

    private void attendanceReportBtnMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_attendanceReportBtnMouseEntered
        if (attendanceReportBtn.getBackground() != DojoTheme.SIDEBAR_ACTIVE) {
            attendanceReportBtn.setBackground(DojoTheme.SIDEBAR_HOVER);
            attendanceReportBtn.setForeground(DojoTheme.SIDEBAR_TEXT_WHITE);
        }
    }//GEN-LAST:event_attendanceReportBtnMouseEntered

    private void attendanceReportBtnMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_attendanceReportBtnMouseExited
        if (attendanceReportBtn.getBackground() != DojoTheme.SIDEBAR_ACTIVE) {
            attendanceReportBtn.setBackground(DojoTheme.SIDEBAR_BG);
            attendanceReportBtn.setForeground(DojoTheme.SIDEBAR_TEXT_MUTED);
        }
    }//GEN-LAST:event_attendanceReportBtnMouseExited

    private void attendanceReportBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_attendanceReportBtnActionPerformed
        setActiveNav(attendanceReportBtn);
        showContentPanel(new AttendanceReportPanel());
    }//GEN-LAST:event_attendanceReportBtnActionPerformed

    private void signOutBtnMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_signOutBtnMouseEntered
        signOutBtn.setBackground(new java.awt.Color(254, 226, 226));
    }//GEN-LAST:event_signOutBtnMouseEntered

    private void signOutBtnMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_signOutBtnMouseExited
        signOutBtn.setBackground(new java.awt.Color(254, 242, 242));
    }//GEN-LAST:event_signOutBtnMouseExited

    private void signOutBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_signOutBtnActionPerformed
        com.cakwei.self.defence.academy.ms.Session.getInstance().logOut();
    }//GEN-LAST:event_signOutBtnActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton attendanceReportBtn;
    private javax.swing.JPanel contentChangingPanel;
    private javax.swing.JLabel headerIconLabel;
    private javax.swing.JLabel headerTitleLabel;
    private javax.swing.JLabel headerUserLabel;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JButton markAttendanceBtn;
    private javax.swing.JButton signOutBtn;
    private javax.swing.JPanel userHeaderPanel;
    // End of variables declaration//GEN-END:variables
}
