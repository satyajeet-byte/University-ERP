package edu.univ.erp.ui;

import javax.swing.*;
import javax.swing.table.TableCellEditor;
import java.awt.*;
import java.util.function.Consumer;

public class ButtonEditor extends AbstractCellEditor implements TableCellEditor {
    private JButton button;
    private String label;
    private Consumer<Integer> action;
    private int row;

    public ButtonEditor(JCheckBox checkBox, String label, Consumer<Integer> action) {
        this.label = label;
        this.action = action;
        button = new JButton();
        button.setOpaque(true);
        button.addActionListener(e -> {
            int clickedRow = row;
            fireEditingStopped();
            action.accept(clickedRow);
        });
    }

    @Override
    public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
        this.row = row;
        button.setText(label);
        return button;
    }

    @Override
    public Object getCellEditorValue() {
        return label;
    }
}
