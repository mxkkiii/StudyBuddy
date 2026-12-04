package studybuddy.ui.components;

import studybuddy.ui.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Function;

/** Dark, borderless table styling plus a few cell renderers. */
public final class Tables {
    private Tables() { }

    public static final String HOVER = "hoverRow";

    /** A model whose cells cannot be edited. */
    public static DefaultTableModel readOnly(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
    }

    public static void style(JTable t) {
        t.setRowHeight(46);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setOpaque(false);
        t.setBackground(Theme.CARD);
        t.setForeground(Theme.TEXT);
        t.setSelectionBackground(Theme.mix(Theme.CARD, Theme.ACCENT, 0.14f));
        t.setSelectionForeground(Theme.TEXT);
        t.setFont(Theme.font(13));
        t.setFillsViewportHeight(false);
        t.setRowSelectionAllowed(true);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setDefaultRenderer(Object.class, new TextCell(SwingConstants.LEFT));
        JTableHeader header = t.getTableHeader();
        header.setReorderingAllowed(false);
        header.setOpaque(false);
        header.setDefaultRenderer(new HeaderCell());
        header.setPreferredSize(new Dimension(100, 38));
        t.addMouseMotionListener(new MouseAdapter() {
            @Override public void mouseMoved(MouseEvent e) {
                Object old = t.getClientProperty(HOVER);
                int row = t.rowAtPoint(e.getPoint());
                if (old == null || (Integer) old != row) { t.putClientProperty(HOVER, row); t.repaint(); }
            }
        });
        t.addMouseListener(new MouseAdapter() {
            @Override public void mouseExited(MouseEvent e) { t.putClientProperty(HOVER, -1); t.repaint(); }
        });
    }

    /** Header on top, rows below (no inner scroll pane, so the page scrolls instead). */
    public static JPanel panel(JTable t) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(t.getTableHeader(), BorderLayout.NORTH);
        p.add(t, BorderLayout.CENTER);
        return p;
    }

    public static void widths(JTable t, int... widths) {
        for (int i = 0; i < widths.length && i < t.getColumnCount(); i++) t.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
    }

    public static void align(JTable t, int column, int alignment) {
        t.getColumnModel().getColumn(column).setCellRenderer(new TextCell(alignment));
    }

    /** Shows the cell's value as a coloured pill. */
    public static void pill(JTable t, int column, Function<Object, Color> color, boolean solidWhenCritical) {
        t.getColumnModel().getColumn(column).setCellRenderer(new PillCell(color, solidWhenCritical));
    }

    static Color rowBackground(JTable t, int row, boolean selected) {
        if (selected) return t.getSelectionBackground();
        Object hover = t.getClientProperty(HOVER);
        if (hover instanceof Integer && (Integer) hover == row) return Theme.mix(Theme.CARD, Theme.SECONDARY_BG, 0.7f);
        return Theme.CARD;
    }

    /** Plain text cell. Cells whose text starts with a colour tag can override the colour with a client property. */
    public static class TextCell extends JLabel implements TableCellRenderer {
        public TextCell(int alignment) {
            setOpaque(true);
            setHorizontalAlignment(alignment);
            setBorder(new EmptyBorder(0, 12, 0, 12));
            setFont(Theme.font(13));
        }

        @Override public Component getTableCellRendererComponent(JTable t, Object value, boolean selected, boolean focus, int row, int col) {
            setText(value == null ? "" : value.toString());
            setForeground(Theme.TEXT);
            setBackground(rowBackground(t, row, selected));
            return this;
        }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            g.setColor(Theme.alpha(Theme.BORDER, 170));
            g.fillRect(0, getHeight() - 1, getWidth(), 1);
        }
    }

    /** Text cell whose colour is chosen from the row (for deadlines that are close or overdue). */
    public static class ColoredTextCell extends TextCell {
        private final java.util.function.BiFunction<JTable, Integer, Color> colorOf;

        public ColoredTextCell(int alignment, java.util.function.BiFunction<JTable, Integer, Color> colorOf) {
            super(alignment);
            this.colorOf = colorOf;
        }

        @Override public Component getTableCellRendererComponent(JTable t, Object value, boolean selected, boolean focus, int row, int col) {
            super.getTableCellRendererComponent(t, value, selected, focus, row, col);
            Color c = colorOf.apply(t, row);
            if (c != null) setForeground(c);
            return this;
        }
    }

    private static class PillCell extends JComponent implements TableCellRenderer {
        private final Function<Object, Color> colorOf;
        private final boolean solidCritical;
        private String text = "";
        private Color color = Theme.TEXT;
        private Color background = Theme.CARD;

        PillCell(Function<Object, Color> colorOf, boolean solidCritical) {
            this.colorOf = colorOf;
            this.solidCritical = solidCritical;
        }

        @Override public Component getTableCellRendererComponent(JTable t, Object value, boolean selected, boolean focus, int row, int col) {
            text = value == null ? "" : value.toString();
            color = colorOf.apply(value);
            background = rowBackground(t, row, selected);
            return this;
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.smooth(g);
            g2.setColor(background);
            g2.fillRect(0, 0, getWidth(), getHeight());
            Pill.paintPill(g2, text, color, solidCritical && text.equals("Critical"), 12, (getHeight() - 22) / 2, 0);
            g2.setColor(Theme.alpha(Theme.BORDER, 170));
            g2.fillRect(0, getHeight() - 1, getWidth(), 1);
            g2.dispose();
        }
    }

    private static class HeaderCell extends JLabel implements TableCellRenderer {
        HeaderCell() {
            setOpaque(false);
            setFont(Theme.bold(11));
            setForeground(Theme.TEXT_SECONDARY);
            setBorder(new EmptyBorder(0, 12, 0, 12));
        }

        @Override public Component getTableCellRendererComponent(JTable t, Object value, boolean selected, boolean focus, int row, int col) {
            setText(value == null ? "" : value.toString().toUpperCase());
            setHorizontalAlignment(t.getColumnModel().getColumn(col).getCellRenderer() instanceof TextCell
                    ? ((TextCell) t.getColumnModel().getColumn(col).getCellRenderer()).getHorizontalAlignment() : SwingConstants.LEFT);
            return this;
        }

        @Override protected void paintComponent(Graphics g) {
            g.setColor(Theme.BORDER);
            g.fillRect(0, getHeight() - 1, getWidth(), 1);
            super.paintComponent(g);
        }
    }
}
