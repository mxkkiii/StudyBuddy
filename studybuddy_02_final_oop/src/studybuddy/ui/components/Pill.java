package studybuddy.ui.components;

import studybuddy.ui.Theme;

import javax.swing.*;
import java.awt.*;

/** A small rounded label used for priority, status and task type. */
public class Pill extends JComponent {
    private String text;
    private Color color;
    private boolean solid;

    public Pill(String text, Color color) { this(text, color, false); }

    public Pill(String text, Color color, boolean solid) {
        this.text = text;
        this.color = color;
        this.solid = solid;
        setFont(Theme.bold(11));
        setOpaque(false);
    }

    public String getText() { return text; }

    public void setPill(String text, Color color, boolean solid) {
        this.text = text;
        this.color = color;
        this.solid = solid;
        revalidate();
        repaint();
    }

    @Override public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        return new Dimension(fm.stringWidth(text) + 20, 22);
    }

    @Override public Dimension getMaximumSize() { return getPreferredSize(); }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        paintPill(g2, text, color, solid, 0, (getHeight() - 22) / 2, getWidth());
        g2.dispose();
    }

    /** Shared drawing code (also used by table cells). Returns the width used. */
    public static int paintPill(Graphics2D g2, String text, Color color, boolean solid, int x, int y, int width) {
        g2.setFont(Theme.bold(11));
        FontMetrics fm = g2.getFontMetrics();
        int w = width > 0 ? width : fm.stringWidth(text) + 20;
        g2.setColor(solid ? color : Theme.alpha(color, 36));
        g2.fillRoundRect(x, y, w, 22, 22, 22);
        g2.setColor(solid ? Theme.BG : color);
        g2.drawString(text, x + (w - fm.stringWidth(text)) / 2, y + (22 - fm.getHeight()) / 2 + fm.getAscent());
        return w;
    }
}
