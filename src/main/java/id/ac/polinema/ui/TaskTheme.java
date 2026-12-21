package id.ac.polinema.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JViewport;
import javax.swing.border.TitledBorder;
import javax.swing.table.JTableHeader;

/**
 * Pewarnaan dark theme (palet README) untuk layar manajemen task.
 */
final class TaskTheme {

    static final Color BACKGROUND = Color.decode("#0B0F19");
    static final Color PANEL = Color.decode("#111827");
    static final Color SECONDARY = Color.decode("#1F2937");
    static final Color CYAN = Color.decode("#22D3EE");
    static final Color MINT = Color.decode("#34D399");
    static final Color TEXT = Color.decode("#E5E7EB");

    private TaskTheme() {
    }

    /** Menerapkan warna ke seluruh komponen di dalam root secara rekursif. */
    static void apply(Container root) {
        root.setBackground(BACKGROUND);
        for (Component c : root.getComponents()) {
            style(c);
            if (c instanceof Container container) {
                apply(container);
            }
        }
    }

    private static void style(Component c) {
        if (c instanceof JTable table) {
            table.setBackground(PANEL);
            table.setForeground(TEXT);
            table.setGridColor(SECONDARY);
            table.setSelectionBackground(CYAN);
            table.setSelectionForeground(BACKGROUND);
            JTableHeader header = table.getTableHeader();
            header.setBackground(SECONDARY);
            header.setForeground(CYAN);
        } else if (c instanceof JScrollPane scroll) {
            scroll.setBackground(PANEL);
            scroll.getViewport().setBackground(PANEL);
            scroll.setBorder(javax.swing.BorderFactory.createLineBorder(SECONDARY));
        } else if (c instanceof JViewport viewport) {
            viewport.setBackground(PANEL);
        } else if (c instanceof JButton button) {
            button.setBackground(SECONDARY);
            button.setForeground(MINT);
            button.setFocusPainted(false);
        } else if (c instanceof JComboBox<?> combo) {
            combo.setBackground(SECONDARY);
            combo.setForeground(TEXT);
        } else if (c instanceof JTextField field) {
            field.setBackground(SECONDARY);
            field.setForeground(TEXT);
            field.setCaretColor(CYAN);
        } else if (c instanceof JLabel label) {
            label.setForeground(TEXT);
        } else if (c instanceof JPanel panel) {
            panel.setBackground(PANEL);
            if (panel.getBorder() instanceof TitledBorder titled) {
                titled.setTitleColor(CYAN);
            }
        }
    }
}
