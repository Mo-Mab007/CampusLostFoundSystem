/*
 * Campus Lost and Found System
 * Team members:
 *   - Mohamed Mabrouk - [25102402]
 *   - Abdullah Ibrahim - [25102335]
 *   - Jana Ibrahim - [25102376]
 *   - Rodina Ayman - [25102337]
 *   - Youssef Nasr - [25102386]
 *   - Farah Tawfik - [25100243]
 *
 * Developed by: Mohamed (GUI bonus). Colors, fonts and small helpers that give every page the same look.
 */
package gui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class Style {
    public static final Color BG = new Color(0xF3F4F9);
    public static final Color SIDEBAR = new Color(0x1E1B4B);
    public static final Color PRIMARY = new Color(0x4F46E5);
    public static final Color GREEN = new Color(0x16A34A);
    public static final Color RED = new Color(0xDC2626);
    public static final Color AMBER = new Color(0xD97706);
    public static final Color GRAY = new Color(0x64748B);
    public static final Color TEXT = new Color(0x1E293B);

    public static final Font BASE = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font BOLD = new Font("SansSerif", Font.BOLD, 14);
    public static final Font TITLE = new Font("SansSerif", Font.BOLD, 26);
    public static final Font BIG = new Font("SansSerif", Font.BOLD, 34);

    public static final String[] CATEGORIES = {"", "Bags", "Electronics", "Keys", "Books", "Wallets", "IDs", "Clothes", "Other"};

    /** Color that belongs to an item or claim status word. */
    public static Color statusColor(String status) {
        if (status.equals("STORED")) return PRIMARY;
        if (status.equals("CLAIMED") || status.equals("PENDING")) return AMBER;
        if (status.equals("RETURNED") || status.equals("VERIFIED")) return GREEN;
        if (status.equals("DISPOSED") || status.equals("REJECTED")) return GRAY;
        return TEXT;
    }

    // ---------- labels ----------

    public static JLabel title(String text) {
        JLabel l = new JLabel(text);
        l.setFont(TITLE);
        l.setForeground(TEXT);
        return l;
    }

    public static JLabel muted(String text) {
        JLabel l = new JLabel(text);
        l.setFont(BASE);
        l.setForeground(GRAY);
        return l;
    }

    public static JLabel heading(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.BOLD, 17));
        l.setForeground(TEXT);
        return l;
    }

    // ---------- fields, buttons, cards ----------

    public static JTextField field() {
        JTextField f = new JTextField();
        f.setFont(BASE);
        f.setPreferredSize(new java.awt.Dimension(200, 32));
        f.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 32));
        return f;
    }

    public static JComboBox<String> categoryBox() {
        JComboBox<String> b = new JComboBox<String>(CATEGORIES);
        b.setFont(BASE);
        b.setBackground(Color.WHITE);
        b.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 32));
        return b;
    }

    /** A small caption above a field, for forms. */
    public static JPanel labeled(String caption, JComponent field) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel l = new JLabel(caption);
        l.setFont(new Font("SansSerif", Font.BOLD, 12));
        l.setForeground(GRAY);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(l);
        p.add(javax.swing.Box.createVerticalStrut(3));
        p.add(field);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 62));
        return p;
    }

    /** A white panel with a thin border: the "card" every block sits on. */
    public static JPanel card() {
        JPanel p = new JPanel(new java.awt.BorderLayout(0, 10));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xE2E8F0)),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));
        return p;
    }

    /** A button with rounded corners and a color. */
    public static JButton button(String text, Color color, ActionListener listener, String command) {
        RoundButton b = new RoundButton(text, color);
        b.setActionCommand(command);
        b.addActionListener(listener);
        return b;
    }

    /** Change the color of a button made by button(), for example to show which one is selected. */
    public static void setButtonColor(JButton b, Color color) {
        ((RoundButton) b).color = color;
        b.repaint();
    }

    private static class RoundButton extends JButton {
        private Color color;

        RoundButton(String text, Color color) {
            super(text);
            this.color = color;
            setFont(BOLD);
            setForeground(Color.WHITE);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color c = !isEnabled() ? new Color(0xCBD5E1) : getModel().isPressed() ? color.darker() : color;
            g.setColor(c);
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g.dispose();
            super.paintComponent(g0);
        }
    }

    // ---------- tables ----------

    public static DefaultTableModel model(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
    }

    public static JTable table(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setFont(BASE);
        t.setRowHeight(30);
        t.setShowGrid(false);
        t.setIntercellSpacing(new java.awt.Dimension(0, 0));
        t.setSelectionBackground(new Color(0xE0E7FF));
        t.setSelectionForeground(TEXT);
        t.getTableHeader().setFont(BOLD);
        t.getTableHeader().setBackground(new Color(0xEEF2FF));
        t.getTableHeader().setForeground(TEXT);
        t.setDefaultRenderer(Object.class, new CellRenderer());
        return t;
    }

    /** Preferred width of each column, in pixels (the table shrinks them if the window is small). */
    public static void widths(JTable t, int... widths) {
        for (int i = 0; i < widths.length; i++) t.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
    }

    public static JScrollPane scroll(JComponent c) {
        JScrollPane s = new JScrollPane(c);
        s.setBorder(BorderFactory.createLineBorder(new Color(0xE2E8F0)));
        s.getViewport().setBackground(Color.WHITE);
        return s;
    }

    /** Striped rows; status words (STORED, CLAIMED, ...) are shown in their color. */
    private static class CellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, selected, false, row, column);
            setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            if (!selected) c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(0xF8FAFC));
            String text = value == null ? "" : value.toString();
            boolean isStatus = text.equals("STORED") || text.equals("CLAIMED") || text.equals("PENDING") || text.equals("RETURNED")
                    || text.equals("VERIFIED") || text.equals("DISPOSED") || text.equals("REJECTED");
            c.setForeground(isStatus ? statusColor(text) : TEXT);
            c.setFont(isStatus ? BOLD : BASE);
            return c;
        }
    }
}
