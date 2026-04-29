import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JTextArea;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import javax.swing.table.JTableHeader;
import java.awt.event.MouseEvent;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.awt.Insets;

/**
 * Small Swing-only theme helper used by the GUI classes.
 * It keeps the app modern-looking without external libraries.
 */
public final class UIStyle {
    public static final Color APP_BACKGROUND = Color.decode("#F4F7FB");
    public static final Color CARD_BACKGROUND = Color.WHITE;
    public static final Color BORDER = Color.decode("#D8E0EA");
    public static final Color TEXT = Color.decode("#172033");
    public static final Color MUTED_TEXT = Color.decode("#64748B");
    public static final Color PRIMARY = Color.decode("#2563EB");
    public static final Color PRIMARY_HOVER = Color.decode("#1D4ED8");
    public static final Color SUCCESS = Color.decode("#16A34A");
    public static final Color DANGER = Color.decode("#DC2626");
    public static final Color TABLE_HEADER = Color.decode("#EEF4FF");
    public static final Color TABLE_GRID = Color.decode("#E5EAF1");

    private static final Font BASE_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 15);
    private static final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font TABLE_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font MONO_FONT = new Font(Font.MONOSPACED, Font.PLAIN, 14);

    private UIStyle() {
    }

    public static void installGlobalDefaults() {
        UIManager.put("Panel.background", APP_BACKGROUND);
        UIManager.put("OptionPane.messageFont", BASE_FONT);
        UIManager.put("OptionPane.buttonFont", BASE_FONT);
        UIManager.put("Label.font", BASE_FONT);
        UIManager.put("Button.font", BUTTON_FONT);
        UIManager.put("TextField.font", BASE_FONT);
        UIManager.put("ComboBox.font", BASE_FONT);
        UIManager.put("Table.font", TABLE_FONT);
        UIManager.put("TableHeader.font", TITLE_FONT);
        UIManager.put("TextArea.font", MONO_FONT);
    }

    public static JPanel createCard(String title) {
        JPanel panel = new JPanel();
        panel.setOpaque(true);
        panel.setBackground(CARD_BACKGROUND);
        panel.setBorder(cardBorder(title));
        return panel;
    }

    public static Border cardBorder(String title) {
        Border line = BorderFactory.createLineBorder(BORDER, 1, true);
        Border padding = BorderFactory.createEmptyBorder(12, 12, 12, 12);

        if (title == null || title.trim().isEmpty()) {
            return BorderFactory.createCompoundBorder(line, padding);
        }

        TitledBorder titled = BorderFactory.createTitledBorder(
                line,
                title,
                TitledBorder.LEFT,
                TitledBorder.TOP,
                TITLE_FONT,
                TEXT
        );
        return BorderFactory.createCompoundBorder(titled, padding);
    }

    public static void stylePrimaryButton(JButton button) {
        styleButton(button, PRIMARY, Color.WHITE);
    }

    public static void styleSuccessButton(JButton button) {
        styleButton(button, SUCCESS, Color.WHITE);
    }

    public static void styleDangerButton(JButton button) {
        styleButton(button, DANGER, Color.WHITE);
    }

    public static void styleSecondaryButton(JButton button) {
        styleButton(button, Color.decode("#E2E8F0"), TEXT);
    }

    private static void styleButton(JButton button, Color background, Color foreground) {
        button.setFont(BUTTON_FONT);
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        button.setMargin(new Insets(8, 12, 8, 12));
        button.setOpaque(true);
        button.setContentAreaFilled(true);
    }

    public static void styleTextField(JTextField field) {
        field.setFont(BASE_FONT);
        field.setForeground(TEXT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
    }

    public static void styleComboBox(JComboBox<?> comboBox) {
        comboBox.setFont(BASE_FONT);
        comboBox.setForeground(TEXT);
        comboBox.setBackground(Color.WHITE);
    }

    public static void styleTable(JTable table) {
        table.setFont(TABLE_FONT);
        table.setForeground(TEXT);
        table.setBackground(Color.WHITE);
        table.setGridColor(TABLE_GRID);
        table.setRowHeight(32);
        table.setShowVerticalLines(false);
        table.setSelectionBackground(Color.decode("#DBEAFE"));
        table.setSelectionForeground(TEXT);
        table.setIntercellSpacing(new java.awt.Dimension(0, 1));

JTableHeader header = table.getTableHeader();
        styleTableHeader(header);
    }

    public static void installTableHeaderToolTips(JTable table, final String[] toolTips) {
        JTableHeader header = new JTableHeader(table.getColumnModel()) {
            
            public String getToolTipText(MouseEvent event) {
                int viewColumn = columnAtPoint(event.getPoint());
                if (viewColumn < 0) {
                    return null;
                }

                int modelColumn = getTable().convertColumnIndexToModel(viewColumn);
                if (modelColumn >= 0 && modelColumn < toolTips.length) {
                    return toolTips[modelColumn];
                }

                return null;
            }
        };

        table.setTableHeader(header);
        styleTableHeader(header);
    }

    private static void styleTableHeader(JTableHeader header) {
        if (header != null) {
            header.setFont(TITLE_FONT);
            header.setBackground(TABLE_HEADER);
            header.setForeground(TEXT);
            header.setReorderingAllowed(false);
        }
    }

    public static void styleScrollPane(JScrollPane scrollPane) {
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER, 1, true));
        scrollPane.getViewport().setBackground(Color.WHITE);
    }

    public static void styleTextArea(JTextArea textArea) {
        textArea.setEditable(false);
        textArea.setFont(MONO_FONT);
        textArea.setForeground(TEXT);
        textArea.setBackground(Color.WHITE);
        textArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    }

    public static void applyFontRecursively(Component component) {
        if (component instanceof JComponent) {
            Font current = component.getFont();
            if (current != null) {
                component.setFont(BASE_FONT.deriveFont(current.getStyle(), Math.max(14f, current.getSize2D())));
            }
        }
        if (component instanceof Container) {
            Component[] children = ((Container) component).getComponents();
            for (Component child : children) {
                applyFontRecursively(child);
            }
        }
    }
}
