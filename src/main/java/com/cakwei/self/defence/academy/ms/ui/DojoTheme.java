package com.cakwei.self.defence.academy.ms.ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.JTableHeader;

/**
 * Shared palette and styling helpers for Minimalist Light / Zen Dojo theme.
 */
public final class DojoTheme {

    public static final Color CANVAS_BG = new Color(241, 245, 249);       // #F1F5F9 (Soft off-white / grey)
    public static final Color CARD_BG = Color.WHITE;                     // #FFFFFF
    public static final Color CARD_BORDER = new Color(226, 232, 240);    // #E2E8F0
    public static final Color BORDER_COLOR = CARD_BORDER;                // #E2E8F0

    public static final Color SIDEBAR_BG = new Color(30, 41, 59);        // #1E293B (Deep Indigo/Navy Slate)
    public static final Color SIDEBAR_ACTIVE = new Color(51, 65, 85);    // #334155 (Active pill)
    public static final Color SIDEBAR_HOVER = new Color(39, 53, 73);     // #273549
    public static final Color SIDEBAR_TEXT_MUTED = new Color(148, 163, 184); // #94A3B8
    public static final Color SIDEBAR_TEXT_WHITE = Color.WHITE;

    public static final Color TEXT_HEADLINE = new Color(15, 23, 42);     // #0F172A (Deep Slate)
    public static final Color TEXT_SUB = new Color(71, 85, 105);         // #475569 (Secondary dark text)
    public static final Color TEXT_MUTED = new Color(100, 116, 139);     // #64748B (Muted grey)

    public static final Color BTN_PRIMARY_BG = new Color(30, 41, 59);    // #1E293B (Navy action button)
    public static final Color BTN_PRIMARY_FG = Color.WHITE;

    public static final Color BTN_DANGER_BG = new Color(220, 38, 38);    // #DC2626
    public static final Color BTN_DANGER_FG = Color.WHITE;

    public static final Color TABLE_HEADER_BG = new Color(248, 250, 252); // #F8FAFC
    public static final Color TABLE_HEADER_FG = new Color(71, 85, 105);   // #475569
    public static final Color TABLE_GRID = new Color(241, 245, 249);      // #F1F5F9
    public static final Color TABLE_SELECT_BG = new Color(238, 242, 255); // #EEF2FF
    public static final Color TABLE_SELECT_FG = new Color(15, 23, 42);    // #0F172A

    private DojoTheme() {
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(34);
        table.setBackground(CARD_BG);
        table.setShowGrid(true);
        table.setGridColor(TABLE_GRID);
        table.setSelectionBackground(TABLE_SELECT_BG);
        table.setSelectionForeground(TABLE_SELECT_FG);
        table.setFont(new Font("Helvetica Neue", Font.PLAIN, 13));

        JTableHeader header = table.getTableHeader();
        header.setBackground(TABLE_HEADER_BG);
        header.setForeground(TABLE_HEADER_FG);
        header.setFont(new Font("Helvetica Neue", Font.BOLD, 12));
        header.setPreferredSize(new Dimension(header.getWidth(), 36));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, CARD_BORDER));
    }

    public static void stylePrimaryButton(JButton button) {
        button.setBackground(BTN_PRIMARY_BG);
        button.setForeground(BTN_PRIMARY_FG);
        button.setFont(new Font("Helvetica Neue", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(6, 16, 6, 16));
        button.putClientProperty("FlatLaf.style", "arc: 12");
    }

    public static void styleDangerButton(JButton button) {
        button.setBackground(BTN_DANGER_BG);
        button.setForeground(BTN_DANGER_FG);
        button.setFont(new Font("Helvetica Neue", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(6, 16, 6, 16));
        button.putClientProperty("FlatLaf.style", "arc: 12");
    }

    public static JPanel createStatCard(String title, String value, String subtitle) {
        JPanel card = new JPanel(new GridLayout(3, 1, 0, 2));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_BORDER, 1),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));
        card.putClientProperty("FlatLaf.style", "arc: 12");

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Helvetica Neue", Font.PLAIN, 12));
        titleLbl.setForeground(TEXT_MUTED);

        JLabel valLbl = new JLabel(value);
        valLbl.setFont(new Font("Helvetica Neue", Font.BOLD, 22));
        valLbl.setForeground(TEXT_HEADLINE);

        JLabel subLbl = new JLabel(subtitle);
        subLbl.setFont(new Font("Helvetica Neue", Font.PLAIN, 11));
        subLbl.setForeground(new Color(16, 185, 129)); // Soft emerald highlight

        card.add(titleLbl);
        card.add(valLbl);
        card.add(subLbl);
        return card;
    }

    public static void updateStatCard(JPanel card, String value, String subtitle) {
        if (card.getComponentCount() > 1 && card.getComponent(1) instanceof JLabel valLbl) {
            valLbl.setText(value);
        }
        if (subtitle != null && card.getComponentCount() > 2 && card.getComponent(2) instanceof JLabel subLbl) {
            subLbl.setText(subtitle);
        }
    }
}
