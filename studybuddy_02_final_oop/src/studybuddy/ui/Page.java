package studybuddy.ui;

import studybuddy.ui.components.Scroll;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Base class of the eight screens. refresh() rebuilds the page from the current backend data. */
public abstract class Page extends JPanel {
    protected final AppContext ctx;
    protected final JPanel body = Ui.vbox();

    protected Page(AppContext ctx) {
        super(new BorderLayout());
        this.ctx = ctx;
        setOpaque(false);
        Scroll.Content content = new Scroll.Content(new BorderLayout());
        content.setBorder(new EmptyBorder(24, 32, 32, 32));
        content.add(body, BorderLayout.NORTH);
        add(Scroll.wrap(content), BorderLayout.CENTER);
    }

    public abstract String title();

    /** Rebuild everything on the page from the backend. */
    public abstract void refresh();

    protected void rebuild(Runnable builder) {
        body.removeAll();
        builder.run();
        body.revalidate();
        body.repaint();
    }

    /** A page header with action buttons on the right. */
    protected JComponent header(String heading, String subtitle, JComponent actions) {
        JPanel p = Ui.transparent(new BorderLayout());
        p.add(header(heading, subtitle), BorderLayout.CENTER);
        JPanel right = Ui.transparent(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.add(actions);
        p.add(right, BorderLayout.EAST);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        return p;
    }

    /** A page header: bold title and a grey subtitle. */
    protected JComponent header(String heading, String subtitle) {
        JPanel p = Ui.vbox();
        Ui.addAll(p, Ui.label(heading, Theme.bold(24), Theme.TEXT), Ui.vgap(4), Ui.muted(subtitle), Ui.vgap(22));
        return p;
    }
}
