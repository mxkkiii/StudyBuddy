package studybuddy.ui.components;

import studybuddy.ui.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;
import java.awt.*;

/** A dark, rounded drop-down list. */
public class DarkComboBox<E> extends JComboBox<E> {

    public DarkComboBox() {
        setUI(new DarkUi());
        setOpaque(false);
        setFont(Theme.font(13));
        setForeground(Theme.TEXT);
        setBorder(new EmptyBorder(0, 4, 0, 0));
        setRenderer(new Renderer());
        setMaximumRowCount(10);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    @SafeVarargs
    public DarkComboBox(E... items) {
        this();
        for (E item : items) addItem(item);
    }

    @Override public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(Math.max(d.width + 8, 140), 38);
    }

    @Override public Dimension getMaximumSize() { return new Dimension(Integer.MAX_VALUE, 38); }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        int r = Theme.RADIUS * 2 - 4;
        g2.setColor(isEnabled() ? Theme.SECONDARY_BG : Theme.CARD);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, r, r);
        g2.setColor(isPopupVisible() ? Theme.ACCENT : Theme.BORDER);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, r, r);
        g2.dispose();
        super.paintComponent(g);
    }

    private static class Renderer extends DefaultListCellRenderer {
        @Override public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean selected, boolean focus) {
            super.getListCellRendererComponent(list, value, index, false, false);
            setFont(Theme.font(13));
            setBorder(new EmptyBorder(8, 12, 8, 12));
            if (index < 0) {
                setOpaque(false);
                setForeground(Theme.TEXT);
            } else {
                setOpaque(true);
                setBackground(selected ? Theme.mix(Theme.CARD, Theme.ACCENT, 0.18f) : Theme.CARD);
                setForeground(selected ? Theme.TEXT : Theme.TEXT_SECONDARY);
            }
            return this;
        }
    }

    private static class DarkUi extends BasicComboBoxUI {
        @Override protected JButton createArrowButton() {
            JButton b = new JButton() {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = Theme.smooth(g);
                    g2.setColor(Theme.TEXT_SECONDARY);
                    g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    int cx = getWidth() / 2, cy = getHeight() / 2;
                    g2.drawLine(cx - 4, cy - 2, cx, cy + 2);
                    g2.drawLine(cx, cy + 2, cx + 4, cy - 2);
                    g2.dispose();
                }
            };
            b.setBorder(null);
            b.setContentAreaFilled(false);
            b.setFocusPainted(false);
            b.setOpaque(false);
            return b;
        }

        @Override public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) { }

        @Override protected ComboPopup createPopup() {
            return new BasicComboPopup(comboBox) {
                @Override protected JScrollPane createScroller() {
                    JScrollPane sp = super.createScroller();
                    Scroll.style(sp);
                    sp.setOpaque(true);
                    sp.setBackground(Theme.CARD);
                    sp.getViewport().setOpaque(true);
                    sp.getViewport().setBackground(Theme.CARD);
                    return sp;
                }

                @Override public void show() {
                    list.setBackground(Theme.CARD);
                    list.setForeground(Theme.TEXT);
                    setBorder(new LineBorder(Theme.BORDER));
                    setBackground(Theme.CARD);
                    super.show();
                }
            };
        }
    }
}
