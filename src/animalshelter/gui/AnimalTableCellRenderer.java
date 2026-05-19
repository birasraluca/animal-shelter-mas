package animalshelter.gui;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

public class AnimalTableCellRenderer extends DefaultTableCellRenderer {

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                   boolean hasFocus, int row, int column) {
        Component cell = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

        cell.setForeground(Color.BLACK);
        cell.setFont(table.getFont());

        boolean adopted = Boolean.parseBoolean(table.getValueAt(row, 6).toString());
        String priority = table.getValueAt(row, 7).toString();

        if (adopted) {
            cell.setBackground(new Color(210, 245, 210));
            if (column == 6 || column == 7) {
                cell.setFont(table.getFont().deriveFont(Font.BOLD));
            }
        } else if ("CRITICAL".equalsIgnoreCase(priority)) {
            cell.setBackground(new Color(255, 205, 205));
            if (column == 7) {
                cell.setForeground(new Color(160, 0, 0));
                cell.setFont(table.getFont().deriveFont(Font.BOLD));
            }
        } else if ("WARNING".equalsIgnoreCase(priority)) {
            cell.setBackground(new Color(255, 235, 200));
            if (column == 7) {
                cell.setForeground(new Color(160, 100, 0));
                cell.setFont(table.getFont().deriveFont(Font.BOLD));
            }
        } else {
            cell.setBackground(Color.WHITE);
        }

        if (isSelected) {
            cell.setBackground(cell.getBackground().darker());
        }

        return cell;
    }
}