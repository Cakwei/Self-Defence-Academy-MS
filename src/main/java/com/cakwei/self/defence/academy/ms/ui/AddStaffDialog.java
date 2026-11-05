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
        panel.setBackground(DojoTheme.CANVAS_BG);
        panel.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 12, 8, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("Add New Staff Member");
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

        JLabel lblPassword = new JLabel("Password:");
        lblPassword.setForeground(DojoTheme.TEXT_SUB);
        gbc.gridy = 3;
        gbc.gridx = 0;
        panel.add(lblPassword, gbc);
        gbc.gridx = 1;
        passwordInput.putClientProperty("FlatLaf.style", "arc: 8");
        panel.add(passwordInput, gbc);

        JLabel lblRole = new JLabel("Role:");
        lblRole.setForeground(DojoTheme.TEXT_SUB);
        gbc.gridy = 4;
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

        DojoTheme.stylePrimaryButton(createBtn);
        createBtn.setPreferredSize(new Dimension(125, 36));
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

