package studybuddy.ui;

import studybuddy.model.Priority;
import studybuddy.model.TaskStatus;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/** Colors, fonts and global look-and-feel settings (the dark minimalist design). */
public final class Theme {
    private Theme() { }

    public static final Color BG = new Color(0x0D0F12);
    public static final Color SIDEBAR = new Color(0x111419);
    public static final Color CARD = new Color(0x171B21);
    public static final Color SECONDARY_BG = new Color(0x1D232B);
    public static final Color ACCENT = new Color(0x8B9CF7);
    public static final Color TEXT = new Color(0xE8EAF0);
    public static final Color TEXT_SECONDARY = new Color(0x9299A5);
    public static final Color SUCCESS = new Color(0x6BCB9A);
    public static final Color WARNING = new Color(0xE8B96A);
    public static final Color DANGER = new Color(0xE47777);
    public static final Color BORDER = new Color(0x272D36);

    public static final int RADIUS = 10;

    private static final String FAMILY = pickFamily();

    private static String pickFamily() {
        Set<String> available = new HashSet<>(Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String f : new String[]{"Inter", "Segoe UI", "SF Pro Text", "Helvetica Neue", "Roboto", "Open Sans", "Arial"})
            if (available.contains(f)) return f;
        return Font.SANS_SERIF;
    }

    public static Font font(int size) { return new Font(FAMILY, Font.PLAIN, size); }
    public static Font bold(int size) { return new Font(FAMILY, Font.BOLD, size); }
    public static Font mono(int size) { return new Font(Font.MONOSPACED, Font.PLAIN, size); }

    public static Color alpha(Color c, int alpha) { return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(255, alpha))); }

    /** t = 0 gives a, t = 1 gives b. */
    public static Color mix(Color a, Color b, float t) {
        return new Color(Math.round(a.getRed() + (b.getRed() - a.getRed()) * t), Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    public static Color priorityColor(Priority p) {
        switch (p) {
            case CRITICAL: case HIGH: return DANGER;
            case MEDIUM: return WARNING;
            default: return SUCCESS;
        }
    }

    public static Color statusColor(TaskStatus s) {
        switch (s) {
            case COMPLETED: return SUCCESS;
            case IN_PROGRESS: return ACCENT;
            case OVERDUE: return DANGER;
            default: return TEXT_SECONDARY;
        }
    }

    /** Anti-aliased graphics for custom painting. */
    public static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        return g2;
    }

    /** Global defaults that Swing components read (tool tips, popup menus, file chooser). Call once at start-up. */
    public static void install() {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); } catch (Exception ignored) { }
        UIManager.put("ToolTip.background", SECONDARY_BG);
        UIManager.put("ToolTip.foreground", TEXT);
        UIManager.put("ToolTip.border", new LineBorder(BORDER));
        UIManager.put("ToolTip.font", font(12));
        UIManager.put("PopupMenu.background", CARD);
        UIManager.put("PopupMenu.border", new LineBorder(BORDER));
        UIManager.put("Panel.background", BG);
        UIManager.put("OptionPane.background", CARD);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("Label.font", font(13));
    }
}
