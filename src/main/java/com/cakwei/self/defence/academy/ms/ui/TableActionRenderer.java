package com.cakwei.self.defence.academy.ms.ui;

import java.awt.Component;
import javax.swing.JTable;
import javax.swing.table.TableCellRenderer;

// Responsible for rendering the action buttons within a table cell
public class TableActionRenderer extends TableActionPanel implements TableCellRenderer {

    public TableActionRenderer() {
        super();
    }

    public TableActionRenderer(boolean showEdit, boolean showDelete) {
        super(showEdit, showDelete);
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        if (isSelected) {
            setBackground(table.getSelectionBackground());
        } else {
            setBackground(table.getBackground());
        }
        return this;
    }
}

