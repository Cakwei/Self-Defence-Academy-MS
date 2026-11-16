package com.cakwei.self.defence.academy.ms.ui;

import java.awt.Component;
import javax.swing.AbstractCellEditor;
import javax.swing.JTable;
import javax.swing.table.TableCellEditor;


// Responsible for capturing mouse clicks on action buttons and triggering
// corresponding TableActionCallback events
public class TableActionEditor extends AbstractCellEditor implements TableCellEditor {

    private final TableActionPanel panel;
    private JTable currentTable;

    public TableActionEditor(TableActionCallback callback) {
        this(callback, true, true);
    }

    public TableActionEditor(TableActionCallback callback, boolean showEdit, boolean showDelete) {
        this.panel = new TableActionPanel(showEdit, showDelete);
        panel.getEditBtn().addActionListener(e -> {
            int row = (currentTable != null) ? currentTable.getEditingRow() : -1;
            fireEditingStopped();
            if (row != -1 && callback != null) {
                callback.onEdit(row);
            }
        });

        panel.getDeleteBtn().addActionListener(e -> {
            int row = (currentTable != null) ? currentTable.getEditingRow() : -1;
            fireEditingStopped();
            if (row != -1 && callback != null) {
                callback.onDelete(row);
            }
        });
    }

    @Override
    public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
        this.currentTable = table;
        if (isSelected) {
            panel.setBackground(table.getSelectionBackground());
        } else {
            panel.setBackground(table.getBackground());
        }
        return panel;
    }

    @Override
    public Object getCellEditorValue() {
        return "";
    }
}
