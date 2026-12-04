package studybuddy.ui.components;

import studybuddy.ui.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** List rows used inside cards (dashboard lists, alerts, sessions). */
public final class Rows {
    private Rows() { }

    /** One row: content on the left (stretches), optional widget on the right, thin line underneath. */
    public static JPanel row(JComponent left, JComponent right) {
        JPanel p = new JPanel(new BorderLayout(12, 0)) {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(Theme.alpha(Theme.BORDER, 200));
                g.fillRect(0, getHeight() - 1, getWidth(), 1);
            }
        };
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(11, 0, 11, 0));
        p.add(left, BorderLayout.CENTER);
        if (right != null) p.add(right, BorderLayout.EAST);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, p.getPreferredSize().height + 2));
        return p;
    }

    /** Two stacked lines of text: a main line and a smaller grey line. */
    public static JPanel twoLines(String main, Color mainColor, String sub, boolean strike) {
        JPanel p = new JPanel(new GridLayout(2, 1, 0, 2));
        p.setOpaque(false);
        JLabel a = new JLabel(strike ? "<html><s>" + studybuddy.ui.Ui.escape(main) + "</s></html>" : main);
        a.setFont(Theme.font(13));
        a.setForeground(mainColor);
        JLabel b = studybuddy.ui.Ui.muted(sub);
        p.add(a);
        p.add(b);
        return p;
    }

    /** Shown instead of a list when there is nothing to show. */
    public static JComponent empty(String text) {
        JLabel l = studybuddy.ui.Ui.muted(text);
        l.setBorder(new EmptyBorder(14, 0, 6, 0));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }
}
