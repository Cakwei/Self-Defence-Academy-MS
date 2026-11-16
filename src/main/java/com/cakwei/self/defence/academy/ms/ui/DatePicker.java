package com.cakwei.self.defence.academy.ms.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.Locale;

/**
 * Reusable Swing DatePicker component that displays a YYYY-MM-DD field
 * with a popup calendar selector.
 */
public class DatePicker extends JPanel {

    private final JTextField dateField = new JTextField();
    private final JButton pickerButton = new JButton("Pick");
    private final JPopupMenu popup = new JPopupMenu();

    private LocalDate selectedDate;
    private YearMonth displayedMonth;

    public DatePicker() {
        this(LocalDate.now());
    }

    public DatePicker(LocalDate initialDate) {
        this.selectedDate = (initialDate != null) ? initialDate : LocalDate.now();
        this.displayedMonth = YearMonth.from(this.selectedDate);

        setLayout(new BorderLayout(6, 0));
        setOpaque(false);

        dateField.setEditable(false);
        dateField.setBackground(Color.WHITE);
        dateField.setFont(new Font("Helvetica Neue", Font.PLAIN, 13));
        dateField.putClientProperty("FlatLaf.style", "arc: 8");
        dateField.setCursor(new Cursor(Cursor.HAND_CURSOR));
        dateField.setText(this.selectedDate.toString());
        dateField.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (isEnabled()) {
                    showCalendarPopup();
                }
            }
        });

        DojoTheme.styleSecondaryButton(pickerButton);
        pickerButton.setPreferredSize(new Dimension(64, 28));
        pickerButton.addActionListener(e -> showCalendarPopup());

        add(dateField, BorderLayout.CENTER);
        add(pickerButton, BorderLayout.EAST);

        popup.setBorder(BorderFactory.createLineBorder(DojoTheme.CARD_BORDER, 1));
    }

    public LocalDate getSelectedDate() {
        return selectedDate;
    }

    public void setSelectedDate(LocalDate date) {
        if (date != null) {
            this.selectedDate = date;
            this.displayedMonth = YearMonth.from(date);
            this.dateField.setText(date.toString());
        }
    }

    public String getDateString() {
        return (selectedDate != null) ? selectedDate.toString() : "";
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        dateField.setEnabled(enabled);
        pickerButton.setEnabled(enabled);
    }

    private void showCalendarPopup() {
        if (selectedDate != null) {
            displayedMonth = YearMonth.from(selectedDate);
        }
        rebuildPopup();
        popup.show(this, 0, getHeight());
    }

    private void rebuildPopup() {
        popup.removeAll();

        JPanel container = new JPanel(new BorderLayout(6, 6));
        container.setBackground(Color.WHITE);
        container.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        container.setPreferredSize(new Dimension(260, 230));

        // Header: prev month, Month Year, next month
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JButton prevBtn = new JButton("<");
        JButton nextBtn = new JButton(">");
        styleNavButton(prevBtn);
        styleNavButton(nextBtn);

        String monthTitle = displayedMonth.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH)
                + " " + displayedMonth.getYear();
        JLabel titleLabel = new JLabel(monthTitle, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Helvetica Neue", Font.BOLD, 13));
        titleLabel.setForeground(DojoTheme.TEXT_HEADLINE);

        prevBtn.addActionListener(e -> {
            displayedMonth = displayedMonth.minusMonths(1);
            rebuildPopup();
            popup.pack();
        });
        nextBtn.addActionListener(e -> {
            displayedMonth = displayedMonth.plusMonths(1);
            rebuildPopup();
            popup.pack();
        });

        header.add(prevBtn, BorderLayout.WEST);
        header.add(titleLabel, BorderLayout.CENTER);
        header.add(nextBtn, BorderLayout.EAST);
        container.add(header, BorderLayout.NORTH);

        // Calendar grid (7 columns)
        JPanel grid = new JPanel(new GridLayout(0, 7, 2, 2));
        grid.setOpaque(false);

        String[] dayNames = {"Mo", "Tu", "We", "Th", "Fr", "Sa", "Su"};
        for (String d : dayNames) {
            JLabel lbl = new JLabel(d, SwingConstants.CENTER);
            lbl.setFont(new Font("Helvetica Neue", Font.BOLD, 11));
            lbl.setForeground(DojoTheme.TEXT_MUTED);
            grid.add(lbl);
        }

        LocalDate firstOfMonth = displayedMonth.atDay(1);
        int startOffset = firstOfMonth.getDayOfWeek().getValue() - 1; // Monday = 0
        for (int i = 0; i < startOffset; i++) {
            grid.add(new JLabel(""));
        }

        int daysInMonth = displayedMonth.lengthOfMonth();
        LocalDate today = LocalDate.now();
        for (int day = 1; day <= daysInMonth; day++) {
            LocalDate date = displayedMonth.atDay(day);
            JButton dayBtn = new JButton(String.valueOf(day));
            dayBtn.setFont(new Font("Helvetica Neue", Font.PLAIN, 12));
            dayBtn.setFocusPainted(false);
            dayBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            dayBtn.setMargin(new java.awt.Insets(2, 2, 2, 2));

            if (date.equals(selectedDate)) {
                dayBtn.setBackground(DojoTheme.BTN_PRIMARY_BG);
                dayBtn.setForeground(Color.WHITE);
                dayBtn.setBorderPainted(false);
            } else if (date.equals(today)) {
                dayBtn.setBackground(new Color(238, 242, 255));
                dayBtn.setForeground(DojoTheme.BTN_PRIMARY_BG);
                dayBtn.setBorder(BorderFactory.createLineBorder(DojoTheme.BTN_PRIMARY_BG, 1));
            } else {
                dayBtn.setBackground(Color.WHITE);
                dayBtn.setForeground(DojoTheme.TEXT_HEADLINE);
                dayBtn.setBorderPainted(false);
            }
            dayBtn.setOpaque(true);

            dayBtn.addActionListener(e -> {
                setSelectedDate(date);
                popup.setVisible(false);
            });
            grid.add(dayBtn);
        }

        container.add(grid, BorderLayout.CENTER);
        popup.add(container);
        popup.revalidate();
        popup.repaint();
    }

    private void styleNavButton(JButton btn) {
        btn.setFont(new Font("Helvetica Neue", Font.BOLD, 12));
        btn.setBackground(new Color(241, 245, 249));
        btn.setForeground(DojoTheme.TEXT_HEADLINE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setPreferredSize(new Dimension(32, 24));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }
}
