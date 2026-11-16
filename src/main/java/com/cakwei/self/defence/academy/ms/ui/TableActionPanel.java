package com.cakwei.self.defence.academy.ms.ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.JButton;
import javax.swing.JPanel;

// Visual container holding the edit and delete action buttons for a table cell
public class TableActionPanel extends JPanel {

    private final JButton editBtn = new JButton("Edit");
    private final JButton deleteBtn = new JButton("Delete");

    public TableActionPanel() {
        this(true, true);
    }

    public TableActionPanel(boolean showEdit, boolean showDelete) {
        setLayout(new FlowLayout(FlowLayout.CENTER, 6, 4));
        setOpaque(true);
        setBackground(Color.WHITE);

        styleButton(editBtn, new Color(37, 99, 235), Color.WHITE, new Dimension(68, 26));
        styleButton(deleteBtn, new Color(220, 38, 38), Color.WHITE, new Dimension(72, 26));

        if (showEdit) {
            add(editBtn);
        }
        if (showDelete) {
            add(deleteBtn);
        }
    }

    private void styleButton(JButton btn, Color bg, Color fg, Dimension size) {
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(new Font("Helvetica Neue", Font.BOLD, 12));
        btn.setPreferredSize(size);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(true);
        btn.setOpaque(true);
        btn.putClientProperty("FlatLaf.style", "arc: 6");
    }

    public JButton getEditBtn() {
        return editBtn;
    }

    public JButton getDeleteBtn() {
        return deleteBtn;
    }
}

