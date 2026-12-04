package studybuddy.ui.components;

import studybuddy.ui.Theme;

import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;

/** Scroll panes with thin, dark scroll bars. */
public final class Scroll {
    private Scroll() { }

    public static JScrollPane wrap(Component c) {
        JScrollPane sp = new JScrollPane(c, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED, ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        style(sp);
        return sp;
    }

    public static void style(JScrollPane sp) {
        sp.setBorder(null);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.getVerticalScrollBar().setUI(new ThinBarUI());
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(12, 0));
        sp.getVerticalScrollBar().setUnitIncrement(20);
        sp.getVerticalScrollBar().setOpaque(false);
        JScrollBar horizontal = sp.getHorizontalScrollBar();      // some scroll panes (combo popups) have none
        if (horizontal != null) {
            horizontal.setUI(new ThinBarUI());
            horizontal.setPreferredSize(new Dimension(0, 12));
            horizontal.setOpaque(false);
        }
    }

    /** A panel for scroll pane content: it follows the width of the window (no horizontal scrolling). */
    public static class Content extends JPanel implements Scrollable {
        public Content(LayoutManager layout) {
            super(layout);
            setOpaque(false);
        }
        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 20; }
        @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return 120; }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }

    private static class ThinBarUI extends BasicScrollBarUI {
        @Override protected JButton createDecreaseButton(int orientation) { return zero(); }
        @Override protected JButton createIncreaseButton(int orientation) { return zero(); }

        private JButton zero() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            b.setMinimumSize(new Dimension(0, 0));
            b.setMaximumSize(new Dimension(0, 0));
            return b;
        }

        @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) { }

        @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty() || !scrollbar.isEnabled()) return;
            Graphics2D g2 = Theme.smooth(g);
            g2.setColor(Theme.alpha(Theme.TEXT_SECONDARY, isThumbRollover() || isDragging ? 150 : 80));
            boolean vertical = scrollbar.getOrientation() == Adjustable.VERTICAL;
            if (vertical) g2.fillRoundRect(r.x + 3, r.y + 2, 6, r.height - 4, 6, 6);
            else g2.fillRoundRect(r.x + 2, r.y + 3, r.width - 4, 6, 6, 6);
            g2.dispose();
        }
    }
}
