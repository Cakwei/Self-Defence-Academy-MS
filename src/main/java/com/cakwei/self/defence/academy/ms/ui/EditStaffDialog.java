package com.cakwei.self.defence.academy.ms.ui;

import com.cakwei.self.defence.academy.ms.Role;
import com.cakwei.self.defence.academy.ms.StaffReport;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.IOException;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Modal dialog for editing an existing staff member's details.
 */
public class EditStaffDialog extends JDialog {

    private String userId;
    private boolean saved = false;

    public final JTextField usernameInput = new JTextField(20);
    public final JTextField emailInput = new JTextField(20);
    public final JComboBox<String> roleInput = new JComboBox<>(new String[]{"ADMIN", "INSTRUCTOR", "FACILITIES_OFFICER"});

    private final JButton saveBtn = new JButton("Save Changes");
    private final JButton cancelBtn = new JButton("Cancel");

    public EditStaffDialog() {
        this(null, true);
    }

    public EditStaffDialog(Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
    }

    public EditStaffDialog(Frame parent, boolean modal, String userId, String username, String email, Role role) {
        super(parent, modal);
        initComponents();
        setRecordData(userId, username, email, role);
    }

    private void initComponents() {
        setTitle("Edit Staff Details");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(DojoTheme.CANVAS_BG);
        panel.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 12, 8, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("Edit Staff Member");
        titleLabel.setFont(new Font("Helvetica Neue", Font.BOLD, 22));
        titleLabel.setForeground(DojoTheme.TEXT_HEADLINE);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);

        JLabel lblUsername = new JLabel("Username:");
        lblUsername.setForeground(DojoTheme.TEXT_SUB);
        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        panel.add(lblUsername, gbc);
        gbc.gridx = 1;
        usernameInput.putClientProperty("FlatLaf.style", "arc: 8");
        panel.add(usernameInput, gbc);

        JLabel lblEmail = new JLabel("Email:");
        lblEmail.setForeground(DojoTheme.TEXT_SUB);
        gbc.gridy = 2;
        gbc.gridx = 0;
        panel.add(lblEmail, gbc);
        gbc.gridx = 1;
        emailInput.putClientProperty("FlatLaf.style", "arc: 8");
        panel.add(emailInput, gbc);

        JLabel lblRole = new JLabel("Role:");
        lblRole.setForeground(DojoTheme.TEXT_SUB);
        gbc.gridy = 3;
        gbc.gridx = 0;
        panel.add(lblRole, gbc);
        gbc.gridx = 1;
        roleInput.putClientProperty("FlatLaf.style", "arc: 8");
        panel.add(roleInput, gbc);

        // Buttons
        JPanel btnPanel = new JPanel();
        btnPanel.setOpaque(false);

        DojoTheme.styleDangerButton(cancelBtn);
        cancelBtn.setPreferredSize(new Dimension(115, 36));
        cancelBtn.addActionListener(e -> dispose());

        DojoTheme.stylePrimaryButton(saveBtn);
        saveBtn.setPreferredSize(new Dimension(125, 36));
        saveBtn.addActionListener(e -> onSave());

        btnPanel.add(cancelBtn);
        btnPanel.add(saveBtn);

        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        panel.add(btnPanel, gbc);

        getContentPane().add(panel);
        pack();
    }

    public void setRecordData(String userId, String username, String email, Role role) {
        this.userId = userId;
        usernameInput.setText(username != null ? username : "");
        emailInput.setText(email != null ? email : "");
        if (role != null) {
            roleInput.setSelectedItem(role.name());
        }
        if (username != null && !username.isBlank()) {
            setTitle("Edit Staff - " + username);
        }
    }

    private void onSave() {
        String username = usernameInput.getText().trim();
        String email = emailInput.getText().trim();
        String selectedRole = (String) roleInput.getSelectedItem();

        if (username.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username and email cannot be empty.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Role role;
        try {
            role = Role.valueOf(selectedRole);
        } catch (IllegalArgumentException | NullPointerException e) {
            role = Role.INSTRUCTOR;
        }

        try {
            StaffReport staffReport = new StaffReport();
            staffReport.updateStaff(userId, username, email, role);
            saved = true;
            JOptionPane.showMessageDialog(this, "Staff member updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Failed to save staff update: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public boolean isSaved() {
        return saved;
    }
}

