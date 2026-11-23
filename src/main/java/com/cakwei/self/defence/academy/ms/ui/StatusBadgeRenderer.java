package com.cakwei.self.defence.academy.ms.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

/**
 * Custom table cell renderer that renders status values as soft rounded pill badges
 * matching the Minimalist Light / Zen Dojo aesthetic.
 */
public class StatusBadgeRenderer extends DefaultTableCellRenderer {

    private static final Color AVAILABLE_BG = new Color(209, 250, 229); // #D1FAE5
    private static final Color AVAILABLE_FG = new Color(6, 95, 70);    // #065F46

    private static final Color FULL_BG = new Color(254, 243, 199);      // #FEF3C7
    private static final Color FULL_FG = new Color(146, 64, 14);       // #92400E

    private static final Color BOOKED_BG = new Color(219, 234, 254);    // #DBEAFE
    private static final Color BOOKED_FG = new Color(30, 64, 175);     // #1E40AF

    private static final Color CANCELLED_BG = new Color(254, 226, 226); // #FEE2E2
    private static final Color CANCELLED_FG = new Color(153, 27, 27);  // #991B1B

    private static final Color RESCHEDULED_BG = new Color(237, 233, 254); // #EDE9FE
    private static final Color RESCHEDULED_FG = new Color(91, 33, 182);   // #5B21B6

    private static final Color DEFAULT_BG = new Color(241, 245, 249);  // #F1F5F9
    private static final Color DEFAULT_FG = new Color(71, 85, 105);    // #475569

    private Color currentBadgeBg = DEFAULT_BG;
    private Color currentBadgeFg = DEFAULT_FG;

    public StatusBadgeRenderer() {
        setHorizontalAlignment(CENTER);
        setOpaque(false);
        setFont(new Font("Helvetica Neue", Font.BOLD, 12));
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
                                                   boolean isSelected, boolean hasFocus, int row, int column) {
        super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

        String text = (value != null) ? value.toString().trim() : "";
        setText(text);

        String upper = text.toUpperCase();
        if (upper.contains("AVAILABLE") || upper.contains("PAID") || upper.contains("SUCCESS")
                || upper.contains("PRESENT") || upper.contains("RESOLVED")
                || upper.equals("IN STOCK") || upper.equals("GOOD")) {
            currentBadgeBg = AVAILABLE_BG;
            currentBadgeFg = AVAILABLE_FG;
        } else if (upper.contains("FULL") || upper.contains("UNPAID") || upper.contains("LATE")
                || upper.contains("OUT OF STOCK") || upper.contains("DAMAGED")) {
            currentBadgeBg = FULL_BG;
            currentBadgeFg = FULL_FG;
        } else if (upper.contains("BOOKED") || upper.contains("IN PROGRESS")) {
            currentBadgeBg = BOOKED_BG;
            currentBadgeFg = BOOKED_FG;
        } else if (upper.contains("CANCELLED") || upper.contains("REFUNDED") || upper.contains("ABSENT")
                || upper.contains("EXPIRED")) {
            currentBadgeBg = CANCELLED_BG;
            currentBadgeFg = CANCELLED_FG;
        } else if (upper.contains("RESCHEDULED") || upper.contains("PENDING")
                || upper.contains("LOW STOCK") || upper.equals("FAIR") || upper.contains("UNDER REPAIR")) {
            currentBadgeBg = RESCHEDULED_BG;
            currentBadgeFg = RESCHEDULED_FG;
        } else if (upper.contains("ADMIN")) {
            currentBadgeBg = new Color(243, 232, 255); // #F3E8FF
            currentBadgeFg = new Color(107, 33, 168);  // #6B21A8
        } else if (upper.contains("INSTRUCTOR")) {
            currentBadgeBg = new Color(224, 242, 254); // #E0F2FE
            currentBadgeFg = new Color(3, 105, 161);   // #0369A1
        } else if (upper.contains("FACILITIES")) {
            currentBadgeBg = new Color(254, 243, 199); // #FEF3C7
            currentBadgeFg = new Color(146, 64, 14);   // #92400E
        } else {
            currentBadgeBg = DEFAULT_BG;
            currentBadgeFg = DEFAULT_FG;
        }

        setForeground(currentBadgeFg);
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int padX = 8;
        int padY = 4;
        int w = getWidth() - (padX * 2);
        int h = getHeight() - (padY * 2);

        if (w > 0 && h > 0) {
            g2.setColor(currentBadgeBg);
            g2.fillRoundRect(padX, padY, w, h, h, h);
        }

        g2.dispose();
        super.paintComponent(g);
    }
}

