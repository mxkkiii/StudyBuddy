package studybuddy.ui.components;

import studybuddy.ui.Icons;
import studybuddy.ui.Theme;
import studybuddy.ui.Ui;

import javax.swing.*;
import java.awt.*;

/** A small number card: caption, big value and a round icon. */
public class StatCard extends Card {
    private final JLabel value = Ui.label("0", Theme.bold(28), Theme.TEXT);
    private final JLabel note = Ui.muted(" ");

    public StatCard(String caption, Icons.Kind icon, Color color) {
        super(18);
        JPanel top = Ui.transparent(new BorderLayout());
        top.add(Ui.muted(caption), BorderLayout.WEST);
        top.add(new JComponent() {
            { setPreferredSize(new Dimension(32, 32)); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.smooth(g);
                g2.setColor(Theme.alpha(color, 30));
                g2.fillOval(0, 0, 31, 31);
                Icons.paint(g2, icon, 7, 7, 18, color);
                g2.dispose();
            }
        }, BorderLayout.EAST);
        JPanel body = Ui.vbox();
        Ui.addAll(body, value, Ui.vgap(2), note);
        add(top, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
    }

    public void set(String text, String small) {
        value.setText(text);
        note.setText(small == null || small.isEmpty() ? " " : small);
    }

    public String getValueText() { return value.getText(); }
}
