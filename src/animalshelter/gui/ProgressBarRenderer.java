package animalshelter.gui;

import javax.swing.*;
import javax.swing.table.TableCellRenderer;
import java.awt.*;

public class ProgressBarRenderer extends JProgressBar implements TableCellRenderer {

    public ProgressBarRenderer() {
        super(0, 100);
        setStringPainted(true);
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
                                                   boolean isSelected, boolean hasFocus,
                                                   int row, int column) {

        int val = Integer.parseInt(value.toString());
        setValue(val);

        setBackground(new Color(235, 235, 235));
        setBorderPainted(false);
        setString(val + "%");

        // Color based on column
        if (column == 3) { // Health
            setForeground(new Color(100, 190, 100));
        } else if (column == 4) { // Hunger
            setForeground(new Color(255, 160, 90));
        } else if (column == 5) { // Happiness
            setForeground(new Color(255, 210, 90));
        }

        return this;
    }
}