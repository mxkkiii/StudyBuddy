package studybuddy.ui.components;

import studybuddy.ui.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.IntConsumer;

/** A row of mutually exclusive options (like tabs), used for the Optimistic / Expected / Pessimistic switch. */
public class SegmentedControl extends JComponent {
    private final String[] options;
    private int selected;
    private IntConsumer onChange = i -> { };

    public SegmentedControl(int initial, String... options) {
        this.options = options;
        this.selected = initial;
        setFont(Theme.font(13));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int i = e.getX() * SegmentedControl.this.options.length / Math.max(1, getWidth());
                select(Math.max(0, Math.min(SegmentedControl.this.options.length - 1, i)));
            }
        });
    }

    public void onChange(IntConsumer listener) { this.onChange = listener; }

    public int getSelectedIndex() { return selected; }

    public void select(int index) {
        if (index == selected) return;
        selected = index;
        repaint();
        onChange.accept(index);
    }

    @Override public Dimension getPreferredSize() { return new Dimension(options.length * 120, 38); }

    @Override public Dimension getMaximumSize() { return new Dimension(options.length * 130, 38); }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        int w = getWidth() - 1, h = getHeight() - 1, r = Theme.RADIUS * 2 - 4;
        g2.setColor(Theme.SECONDARY_BG);
        g2.fillRoundRect(0, 0, w, h, r, r);
        g2.setColor(Theme.BORDER);
        g2.drawRoundRect(0, 0, w, h, r, r);
        int seg = getWidth() / options.length;
        for (int i = 0; i < options.length; i++) {
            if (i == selected) {
                g2.setColor(Theme.alpha(Theme.ACCENT, 46));
                g2.fillRoundRect(i * seg + 3, 3, seg - 5, h - 5, r - 4, r - 4);
            }
            g2.setFont(i == selected ? Theme.bold(13) : Theme.font(13));
            g2.setColor(i == selected ? Theme.ACCENT : Theme.TEXT_SECONDARY);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(options[i], i * seg + (seg - fm.stringWidth(options[i])) / 2, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
        }
        g2.dispose();
    }
}
