package studybuddy.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Small layout and text helpers shared by every page. */
public final class Ui {
    private Ui() { }

    private static final DateTimeFormatter SHORT = DateTimeFormatter.ofPattern("EEE, MMM d", Locale.ENGLISH);
    private static final DateTimeFormatter COMPACT = DateTimeFormatter.ofPattern("MMM d", Locale.ENGLISH);
    private static final DateTimeFormatter LONG = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.ENGLISH);

    public static String hours(double h) { return String.format(Locale.ROOT, "%.1fh", h); }
    public static String shortDate(LocalDate d) { return d.format(SHORT); }
    public static String compactDate(LocalDate d) { return d.format(COMPACT); }
    public static String longDate(LocalDate d) { return d.format(LONG); }

    public static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    public static JLabel title(String text) { return label(text, Theme.bold(18), Theme.TEXT); }
    public static JLabel heading(String text) { return label(text, Theme.bold(14), Theme.TEXT); }
    public static JLabel muted(String text) { return label(text, Theme.font(12), Theme.TEXT_SECONDARY); }
    public static JLabel body(String text) { return label(text, Theme.font(13), Theme.TEXT); }

    /** A label that wraps its text at the given pixel width. */
    public static JLabel wrapped(String text, Color color, int widthPx) {
        JLabel l = new JLabel("<html><body style='width:" + widthPx + "px'>" + escape(text) + "</body></html>");
        l.setFont(Theme.font(13));
        l.setForeground(color);
        return l;
    }

    public static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    public static JPanel vbox() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        return p;
    }

    public static JPanel hbox() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.X_AXIS));
        p.setOpaque(false);
        return p;
    }

    public static JPanel transparent(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setOpaque(false);
        return p;
    }

    /** Adds components to a vertical BoxLayout, all aligned to the left. */
    public static void addAll(JPanel box, Component... items) {
        for (Component c : items) {
            if (c instanceof JComponent) ((JComponent) c).setAlignmentX(Component.LEFT_ALIGNMENT);
            box.add(c);
        }
    }

    public static Component vgap(int h) { return Box.createVerticalStrut(h); }
    public static Component hgap(int w) { return Box.createHorizontalStrut(w); }

    /** Small grey caption above a field. */
    public static JPanel field(String caption, JComponent input) {
        JPanel p = vbox();
        addAll(p, muted(caption), vgap(6), input);
        return p;
    }

    public static JLabel errorLabel() {
        JLabel l = label(" ", Theme.font(12), Theme.DANGER);
        l.setBorder(new EmptyBorder(2, 0, 2, 0));
        return l;
    }

    /** Shows or hides an inline error message (a blank text hides it). */
    public static void setError(JLabel label, String text) {
        boolean blank = text == null || text.trim().isEmpty();
        label.setText(blank ? " " : text);
        label.setVisible(!blank);
    }

    public static Component fixedHeight(JComponent c, int height) {
        c.setPreferredSize(new Dimension(c.getPreferredSize().width, height));
        c.setMinimumSize(new Dimension(0, height));
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        return c;
    }

    public static JComponent divider() {
        JComponent d = new JComponent() {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(Theme.BORDER);
                g.fillRect(0, 0, getWidth(), 1);
            }
        };
        d.setPreferredSize(new Dimension(1, 1));
        d.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return d;
    }
}
