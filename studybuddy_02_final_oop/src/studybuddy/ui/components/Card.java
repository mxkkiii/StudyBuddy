package studybuddy.ui.components;

import studybuddy.ui.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** A rounded panel with a subtle border (no shadows). */
public class Card extends JPanel {
    private final Color fill;

    public Card() { this(Theme.CARD, 20); }

    public Card(int padding) { this(Theme.CARD, padding); }

    public Card(Color fill, int padding) {
        super(new BorderLayout());
        this.fill = fill;
        setOpaque(false);
        setBorder(new EmptyBorder(padding, padding, padding, padding));
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        g2.setColor(fill);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, Theme.RADIUS * 2, Theme.RADIUS * 2);
        g2.setColor(Theme.BORDER);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, Theme.RADIUS * 2, Theme.RADIUS * 2);
        g2.dispose();
    }
}
