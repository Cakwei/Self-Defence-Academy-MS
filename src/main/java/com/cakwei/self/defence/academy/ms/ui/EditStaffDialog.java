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
        setTitle("Edit Admin Details");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(30, 41, 59));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 12, 8, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("Edit Staff Member");
        titleLabel.setFont(new Font("Helvetica Neue", Font.BOLD, 22));
        titleLabel.setForeground(new Color(255, 255, 255));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        panel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        panel.add(usernameInput, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        panel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        panel.add(emailInput, gbc);

        gbc.gridy = 3;
        gbc.gridx = 0;
        panel.add(new JLabel("Role:"), gbc);
        gbc.gridx = 1;
        panel.add(roleInput, gbc);

        // Buttons
        JPanel btnPanel = new JPanel();
        btnPanel.setOpaque(false);

        cancelBtn.setBackground(new Color(239, 68, 68));
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setPreferredSize(new Dimension(115, 36));
        cancelBtn.setFocusPainted(false);
        cancelBtn.setBorderPainted(false);
        cancelBtn.setContentAreaFilled(true);
        cancelBtn.setOpaque(true);
        cancelBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cancelBtn.addActionListener(e -> dispose());

        saveBtn.setBackground(new Color(79, 70, 229));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setPreferredSize(new Dimension(125, 36));
        saveBtn.setFocusPainted(false);
        saveBtn.setBorderPainted(false);
        saveBtn.setContentAreaFilled(true);
        saveBtn.setOpaque(true);
        saveBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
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

