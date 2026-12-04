package studybuddy.ui.components;

import studybuddy.ui.Icons;
import studybuddy.ui.Theme;

import javax.swing.*;
import java.awt.*;

/** A flat button in four styles: primary (accent), secondary, ghost and danger. */
public class DarkButton extends JButton {
    public enum Style { PRIMARY, SECONDARY, GHOST, DANGER }

    private final Style style;
    private final Icons.Kind icon;

    public DarkButton(String text, Style style) { this(text, style, null); }

    public DarkButton(String text, Style style, Icons.Kind icon) {
        super(text);
        this.style = style;
        this.icon = icon;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFont(style == Style.PRIMARY ? Theme.bold(13) : Theme.font(13));
    }

    @Override public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        int w = 32 + (getText().isEmpty() ? 0 : fm.stringWidth(getText()));
        if (icon != null) w += 16 + (getText().isEmpty() ? 0 : 8);
        if (getText().isEmpty() && icon != null) w = 38;
        return new Dimension(w, 38);
    }

    @Override public Dimension getMaximumSize() { return getPreferredSize(); }

    private Color foreground() {
        switch (style) {
            case PRIMARY: return Theme.BG;
            case DANGER: return Theme.DANGER;
            case GHOST: return getModel().isRollover() ? Theme.TEXT : Theme.TEXT_SECONDARY;
            default: return Theme.TEXT;
        }
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        boolean hover = getModel().isRollover(), pressed = getModel().isPressed();
        int w = getWidth() - 1, h = getHeight() - 1, r = Theme.RADIUS * 2 - 4;
        float dim = isEnabled() ? 1f : 0.4f;
        Color bg = null, border = null;
        switch (style) {
            case PRIMARY: bg = pressed ? Theme.mix(Theme.ACCENT, Theme.BG, 0.2f) : hover ? Theme.mix(Theme.ACCENT, Color.WHITE, 0.12f) : Theme.ACCENT; break;
            case SECONDARY: bg = hover ? Theme.mix(Theme.SECONDARY_BG, Theme.TEXT, 0.06f) : Theme.SECONDARY_BG; border = Theme.BORDER; break;
            case GHOST: bg = hover ? Theme.SECONDARY_BG : null; break;
            default: bg = Theme.alpha(Theme.DANGER, hover ? 46 : 24); border = Theme.alpha(Theme.DANGER, 90);
        }
        if (dim < 1f) g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, dim));
        if (bg != null) { g2.setColor(bg); g2.fillRoundRect(0, 0, w, h, r, r); }
        if (border != null) { g2.setColor(border); g2.drawRoundRect(0, 0, w, h, r, r); }
        Color fg = foreground();
        FontMetrics fm = g2.getFontMetrics(getFont());
        boolean hasText = !getText().isEmpty();
        int contentW = (hasText ? fm.stringWidth(getText()) : 0) + (icon != null ? 16 + (hasText ? 8 : 0) : 0);
        int x = (getWidth() - contentW) / 2;
        if (icon != null) { Icons.paint(g2, icon, x, (getHeight() - 16) / 2f, 16, fg); x += 24; }
        if (hasText) {
            g2.setFont(getFont());
            g2.setColor(fg);
            g2.drawString(getText(), x, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
        }
        g2.dispose();
    }
}
