package studybuddy.ui.components;

import studybuddy.ui.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

/** A rounded text field with a placeholder and an accent border while focused. */
public class DarkTextField extends JTextField {
    private String placeholder = "";

    public DarkTextField() { this(""); }

    public DarkTextField(String text) {
        super(text);
        setOpaque(false);
        setFont(Theme.font(13));
        setForeground(Theme.TEXT);
        setCaretColor(Theme.TEXT);
        setSelectionColor(Theme.alpha(Theme.ACCENT, 100));
        setSelectedTextColor(Theme.TEXT);
        setDisabledTextColor(Theme.TEXT_SECONDARY);
        setBorder(new EmptyBorder(9, 12, 9, 12));
        addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { repaint(); }
            @Override public void focusLost(FocusEvent e) { repaint(); }
        });
    }

    public DarkTextField placeholder(String text) {
        this.placeholder = text;
        return this;
    }

    @Override public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(Math.max(d.width, 120), 38);
    }

    @Override public Dimension getMaximumSize() { return new Dimension(Integer.MAX_VALUE, 38); }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        int r = Theme.RADIUS * 2 - 4;
        g2.setColor(isEnabled() ? Theme.SECONDARY_BG : Theme.CARD);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, r, r);
        g2.setColor(isFocusOwner() ? Theme.ACCENT : Theme.BORDER);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, r, r);
        if (getText().isEmpty() && !placeholder.isEmpty()) {
            g2.setFont(getFont());
            g2.setColor(Theme.alpha(Theme.TEXT_SECONDARY, 150));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(placeholder, getInsets().left, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
