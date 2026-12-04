package studybuddy.ui.components;

import studybuddy.ui.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

/** A rounded multi-line text input (used for session notes). */
public class DarkTextArea extends JTextArea {
    private String placeholder = "";

    public DarkTextArea(int rows) {
        super(rows, 20);
        setOpaque(false);
        setLineWrap(true);
        setWrapStyleWord(true);
        setFont(Theme.font(13));
        setForeground(Theme.TEXT);
        setCaretColor(Theme.TEXT);
        setSelectionColor(Theme.alpha(Theme.ACCENT, 100));
        setBorder(new EmptyBorder(9, 12, 9, 12));
        addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { repaint(); }
            @Override public void focusLost(FocusEvent e) { repaint(); }
        });
    }

    public DarkTextArea placeholder(String text) {
        this.placeholder = text;
        return this;
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        int r = Theme.RADIUS * 2 - 4;
        g2.setColor(Theme.SECONDARY_BG);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, r, r);
        g2.setColor(isFocusOwner() ? Theme.ACCENT : Theme.BORDER);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, r, r);
        if (getText().isEmpty() && !placeholder.isEmpty()) {
            g2.setFont(getFont());
            g2.setColor(Theme.alpha(Theme.TEXT_SECONDARY, 150));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(placeholder, getInsets().left, getInsets().top + fm.getAscent());
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
