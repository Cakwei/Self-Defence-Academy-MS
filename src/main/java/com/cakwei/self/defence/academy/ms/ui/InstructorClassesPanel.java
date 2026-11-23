package com.cakwei.self.defence.academy.ms.ui;

import com.cakwei.self.defence.academy.ms.ClassSchedule;
import com.cakwei.self.defence.academy.ms.Session;
import com.cakwei.self.defence.academy.ms.managers.BookingManager;
import com.cakwei.self.defence.academy.ms.managers.ClassManager;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.HierarchyEvent;
import java.io.IOException;
import java.util.List;

/**
 * Instructor panel for creating, editing, cancelling classes and viewing enrolled student rosters.
 */
public class InstructorClassesPanel extends JPanel {

    private final ClassManager classManager = new ClassManager();
    private final BookingManager bookingManager = new BookingManager();

    private DefaultTableModel classesModel;
    private TableRowSorter<DefaultTableModel> classesSorter;

    private JButton createBtn;
    private JButton editBtn;
    private JButton cancelBtn;
    private JButton rosterBtn;
    private JButton refreshBtn;
    private JTextField searchField;
    private JTable classesTable;
    private JLabel titleLabel;

    public InstructorClassesPanel() {
        initUI();
        setupTable();
        loadClasses();
        addHierarchyListener(evt -> {
            if ((evt.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing()) {
                loadClasses();
            }
        });
    }

    private void initUI() {
        setBackground(DojoTheme.CANVAS_BG);
        setLayout(new BorderLayout(0, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel headerPanel = new JPanel(new BorderLayout(0, 8));
        headerPanel.setBackground(DojoTheme.CANVAS_BG);

        titleLabel = new JLabel("Manage My Classes");
        titleLabel.setFont(new Font("Helvetica Neue", Font.BOLD, 24));
        titleLabel.setForeground(DojoTheme.TEXT_HEADLINE);
        headerPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel toolbar = new JPanel(new BorderLayout(8, 6));
        toolbar.setBackground(DojoTheme.CARD_BG);
        toolbar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DojoTheme.CARD_BORDER, 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));

        JPanel leftActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        leftActions.setOpaque(false);

        createBtn = new JButton("+ Create Class");
        editBtn = new JButton("Edit / Reschedule");
        cancelBtn = new JButton("Cancel Class");
        rosterBtn = new JButton("View Roster");
        refreshBtn = new JButton("Refresh");

        DojoTheme.stylePrimaryButton(createBtn);
        DojoTheme.styleSecondaryButton(editBtn);
        DojoTheme.styleDangerButton(cancelBtn);
        DojoTheme.styleSecondaryButton(rosterBtn);
        DojoTheme.styleSecondaryButton(refreshBtn);

        leftActions.add(createBtn);
        leftActions.add(editBtn);
        leftActions.add(cancelBtn);
        leftActions.add(rosterBtn);
        leftActions.add(refreshBtn);

        JPanel rightFilters = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightFilters.setOpaque(false);

        searchField = new JTextField(16);
        searchField.putClientProperty("JTextField.placeholderText", "Search classes...");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { applyFilter(); }
            public void removeUpdate(DocumentEvent e) { applyFilter(); }
            public void changedUpdate(DocumentEvent e) { applyFilter(); }
        });

        rightFilters.add(new JLabel("Search:"));
        rightFilters.add(searchField);

        toolbar.add(leftActions, BorderLayout.WEST);
        toolbar.add(rightFilters, BorderLayout.EAST);
        headerPanel.add(toolbar, BorderLayout.CENTER);
        add(headerPanel, BorderLayout.NORTH);

        classesModel = new DefaultTableModel(
                new Object[]{"Class ID", "Class Name", "Discipline", "Instructor", "Date", "Time", "Fee ($)", "Seats (Enrolled/Max)", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        classesTable = new JTable(classesModel);
        DojoTheme.styleTable(classesTable);
        classesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        classesTable.setRowHeight(28);
        classesTable.getColumnModel().getColumn(8).setCellRenderer(new StatusBadgeRenderer());

        JScrollPane scrollPane = new JScrollPane(classesTable);
        scrollPane.getViewport().setBackground(DojoTheme.CARD_BG);
        scrollPane.setBorder(BorderFactory.createLineBorder(DojoTheme.CARD_BORDER, 1));
        add(scrollPane, BorderLayout.CENTER);

        createBtn.addActionListener(e -> handleCreateClass());
        editBtn.addActionListener(e -> handleEditClass());
        cancelBtn.addActionListener(e -> handleCancelClass());
        rosterBtn.addActionListener(e -> handleViewRoster());
        refreshBtn.addActionListener(e -> loadClasses());
    }

    private void setupTable() {
        classesSorter = new TableRowSorter<>(classesModel);
        classesTable.setRowSorter(classesSorter);
    }

    private void applyFilter() {
        String q = searchField.getText().trim();
        classesSorter.setRowFilter(q.isEmpty() ? null : RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(q)));
    }

    public void loadClasses() {
        classesModel.setRowCount(0);
        String currentInstructor = Session.getInstance().getUsername();
        if (currentInstructor == null || currentInstructor.isBlank()) {
            return;
        }

        try {
            classManager.expirePastClasses();
            List<ClassSchedule> all = classManager.getAllClasses();
            for (ClassSchedule cs : all) {
                if (!currentInstructor.equalsIgnoreCase(cs.getInstructorName())) {
                    continue;
                }
                int enrolled = bookingManager.getEnrolledCount(cs.getClassId());
                classesModel.addRow(new Object[]{
                        cs.getClassId(),
                        cs.getClassName(),
                        cs.getDiscipline(),
                        cs.getInstructorName(),
                        cs.getScheduleDate(),
                        cs.getScheduleTime(),
                        String.format("%.2f", cs.getFee()),
                        enrolled + " / " + cs.getCapacity(),
                        cs.getStatus()
                });
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Failed to load classes: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String getSelectedClassId() {
        int row = classesTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a class first.", "Notice", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        int modelRow = classesTable.convertRowIndexToModel(row);
        return (String) classesModel.getValueAt(modelRow, 0);
    }

    private void handleCreateClass() {
        Frame parentFrame = (Frame) SwingUtilities.getWindowAncestor(this);
        CreateClassDialog dialog = new CreateClassDialog(parentFrame, classManager);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            loadClasses();
        }
    }

    private boolean isOwnedByCurrentInstructor(ClassSchedule cs) {
        String currentInstructor = Session.getInstance().getUsername();
        if (currentInstructor == null || currentInstructor.isBlank()) {
            return true;
        }
        return currentInstructor.equalsIgnoreCase(cs.getInstructorName());
    }

    private void handleEditClass() {
        String classId = getSelectedClassId();
        if (classId == null) return;

        try {
            ClassSchedule cs = classManager.getClassById(classId);
            if (cs == null) {
                JOptionPane.showMessageDialog(this, "Class not found.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!isOwnedByCurrentInstructor(cs)) {
                JOptionPane.showMessageDialog(this, "You can only edit your own classes.", "Permission Denied", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if ("CANCELLED".equalsIgnoreCase(cs.getStatus())) {
                JOptionPane.showMessageDialog(this, "Cannot edit a cancelled class.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Frame parentFrame = (Frame) SwingUtilities.getWindowAncestor(this);
            EditClassDialog dialog = new EditClassDialog(parentFrame, cs, classManager, bookingManager);
            dialog.setVisible(true);
            if (dialog.isSaved()) {
                loadClasses();
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Failed to load class: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleCancelClass() {
        String classId = getSelectedClassId();
        if (classId == null) return;

        try {
            ClassSchedule cs = classManager.getClassById(classId);
            if (cs == null) {
                JOptionPane.showMessageDialog(this, "Class not found.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!isOwnedByCurrentInstructor(cs)) {
                JOptionPane.showMessageDialog(this, "You can only cancel your own classes.", "Permission Denied", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if ("CANCELLED".equalsIgnoreCase(cs.getStatus())) {
                JOptionPane.showMessageDialog(this, "This class is already cancelled.", "Notice", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Cancel class " + classId + "? Students will see it marked as CANCELLED.",
                    "Confirm Cancel",
                    JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;

            cs.setStatus("CANCELLED");
            classManager.updateClass(cs);
            loadClasses();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Failed to cancel class: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleViewRoster() {
        String classId = getSelectedClassId();
        if (classId == null) return;

        String className = "";
        int row = classesTable.getSelectedRow();
        if (row >= 0) {
            int modelRow = classesTable.convertRowIndexToModel(row);
            className = String.valueOf(classesModel.getValueAt(modelRow, 1));
        }
        Frame parentFrame = (Frame) SwingUtilities.getWindowAncestor(this);
        ClassRosterDialog dialog = new ClassRosterDialog(parentFrame, classId, className, bookingManager);
        dialog.setVisible(true);
    }
}
