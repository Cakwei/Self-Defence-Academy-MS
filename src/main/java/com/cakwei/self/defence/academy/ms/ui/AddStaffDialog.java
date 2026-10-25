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
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/**
 * Modal dialog for creating/registering a new staff member.
 */
public class AddStaffDialog extends JDialog {

    private boolean created = false;

    public final JTextField usernameInput = new JTextField(20);
    public final JTextField emailInput = new JTextField(20);
    public final JPasswordField passwordInput = new JPasswordField(20);
    public final JComboBox<String> roleInput = new JComboBox<>(new String[]{"ADMIN", "INSTRUCTOR", "FACILITIES_OFFICER"});

    private final JButton createBtn = new JButton("Create Staff");
    private final JButton cancelBtn = new JButton("Cancel");

    public AddStaffDialog() {
        this(null, true);
    }

    public AddStaffDialog(Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
    }

    private void initComponents() {
        setTitle("Add New Staff Member");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(248, 250, 252));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 12, 8, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("Add New Staff Member");
        titleLabel.setFont(new Font("Helvetica Neue", Font.BOLD, 22));
        titleLabel.setForeground(new Color(15, 23, 42));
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
        panel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        panel.add(passwordInput, gbc);

        gbc.gridy = 4;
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

        createBtn.setBackground(new Color(79, 70, 229));
        createBtn.setForeground(Color.WHITE);
        createBtn.setPreferredSize(new Dimension(125, 36));
        createBtn.setFocusPainted(false);
        createBtn.setBorderPainted(false);
        createBtn.setContentAreaFilled(true);
        createBtn.setOpaque(true);
        createBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        createBtn.addActionListener(e -> onCreate());

        btnPanel.add(cancelBtn);
        btnPanel.add(createBtn);

        gbc.gridy = 5;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        panel.add(btnPanel, gbc);

        getContentPane().add(panel);
        pack();
    }

    private void onCreate() {
        String username = usernameInput.getText().trim();
        String email = emailInput.getText().trim();
        String password = new String(passwordInput.getPassword());
        String selectedRole = (String) roleInput.getSelectedItem();

        Role role;
        try {
            role = Role.valueOf(selectedRole);
        } catch (IllegalArgumentException | NullPointerException e) {
            role = Role.INSTRUCTOR;
        }

        try {
            StaffReport staffReport = new StaffReport();
            staffReport.addStaff(username, email, password, role);
            created = true;
            JOptionPane.showMessageDialog(this, "Staff member created successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Failed to create staff member: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isCreated() {
        return created;
    }
}

