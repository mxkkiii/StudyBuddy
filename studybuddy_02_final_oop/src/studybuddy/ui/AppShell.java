package studybuddy.ui;

import studybuddy.model.StudyItem;
import studybuddy.ui.components.Rows;
import studybuddy.ui.pages.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** The whole window content: sidebar on the left, top bar and the current page on the right. */
public class AppShell extends JPanel {
    private final AppContext ctx;
    private final Map<Nav, Page> pages = new EnumMap<>(Nav.class);
    private final Map<Nav, SidebarItem> items = new EnumMap<>(Nav.class);
    private final CardLayout cards = new CardLayout();
    private final JPanel center = new JPanel(cards);
    private final TopBar topBar;
    private Nav current = Nav.DASHBOARD;

    public AppShell(AppContext ctx) {
        super(new BorderLayout());
        this.ctx = ctx;
        setBackground(Theme.BG);

        pages.put(Nav.DASHBOARD, new DashboardPage(ctx, this::show));
        pages.put(Nav.SUBJECTS, new SubjectsPage(ctx));
        pages.put(Nav.TASKS, new TasksPage(ctx));
        pages.put(Nav.SCHEDULE, new SchedulePage(ctx));
        pages.put(Nav.SESSIONS, new SessionsPage(ctx));
        pages.put(Nav.REPORTS, new ReportsPage(ctx));
        pages.put(Nav.SIMULATOR, new SimulatorPage(ctx));
        pages.put(Nav.SETTINGS, new SettingsPage(ctx));

        center.setOpaque(false);
        for (Nav n : Nav.values()) center.add(pages.get(n), n.name());
        topBar = new TopBar();

        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(Theme.BG);
        right.add(topBar, BorderLayout.NORTH);
        right.add(center, BorderLayout.CENTER);
        add(buildSidebar(), BorderLayout.WEST);
        add(right, BorderLayout.CENTER);

        ctx.setToastSink(topBar::toast);
        ctx.addChangeListener(() -> { pages.get(current).refresh(); topBar.refresh(); });
        show(Nav.DASHBOARD);
    }

    public Nav current() { return current; }

    public Page page(Nav nav) { return pages.get(nav); }

    public TopBar topBar() { return topBar; }

    public void show(Nav nav) {
        current = nav;
        ctx.planner().refreshAll(ctx.today());
        pages.get(nav).refresh();
        cards.show(center, nav.name());
        for (Map.Entry<Nav, SidebarItem> e : items.entrySet()) e.getValue().repaint();
        topBar.refresh();
    }

    // ------------------------------------------------------------------ sidebar
    private JComponent buildSidebar() {
        JPanel side = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(Theme.SIDEBAR);
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(Theme.BORDER);
                g.fillRect(getWidth() - 1, 0, 1, getHeight());
            }
        };
        side.setOpaque(false);
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBorder(new EmptyBorder(22, 14, 18, 14));
        side.setPreferredSize(new Dimension(236, 100));

        JPanel logo = Ui.transparent(new BorderLayout(10, 0));
        logo.setBorder(new EmptyBorder(0, 8, 0, 0));
        logo.add(new JComponent() {
            { setPreferredSize(new Dimension(30, 30)); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.smooth(g);
                Icons.paint(g2, Icons.Kind.LOGO, 0, 0, 30, Theme.ACCENT);
                g2.dispose();
            }
        }, BorderLayout.WEST);
        logo.add(Ui.label("StudyBuddy", Theme.bold(17), Theme.TEXT), BorderLayout.CENTER);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        logo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        side.add(logo);
        side.add(Ui.vgap(28));
        for (Nav n : Nav.values()) {
            SidebarItem item = new SidebarItem(n);
            items.put(n, item);
            item.setAlignmentX(Component.LEFT_ALIGNMENT);
            side.add(item);
            side.add(Ui.vgap(4));
        }
        side.add(Box.createVerticalGlue());
        JLabel foot = Ui.muted("Changes are saved automatically");
        foot.setBorder(new EmptyBorder(0, 10, 0, 0));
        foot.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(foot);
        return side;
    }

    private class SidebarItem extends JComponent {
        private final Nav nav;
        private boolean hover;

        SidebarItem(Nav nav) {
            this.nav = nav;
            setPreferredSize(new Dimension(100, 40));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) { AppShell.this.show(nav); }
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }

        boolean selected() { return current == nav; }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.smooth(g);
            if (selected() || hover) {
                g2.setColor(selected() ? Theme.alpha(Theme.ACCENT, 30) : Theme.SECONDARY_BG);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            }
            if (selected()) {
                g2.setColor(Theme.ACCENT);
                g2.fillRoundRect(0, 10, 3, getHeight() - 20, 3, 3);
            }
            Color c = selected() ? Theme.ACCENT : hover ? Theme.TEXT : Theme.TEXT_SECONDARY;
            Icons.paint(g2, nav.icon(), 14, (getHeight() - 18) / 2f, 18, c);
            g2.setFont(selected() ? Theme.bold(13) : Theme.font(13));
            g2.setColor(selected() ? Theme.TEXT : c);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(nav.label(), 44, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }

    // ------------------------------------------------------------------ top bar
    public class TopBar extends JPanel {
        private final JLabel title = Ui.label("", Theme.bold(18), Theme.TEXT);
        private final JLabel date = Ui.muted("");
        private final JLabel toast = new JLabel(" ");
        private final BellButton bell = new BellButton();
        private final ProfileChip profile = new ProfileChip();
        private Timer toastTimer;

        TopBar() {
            super(new BorderLayout());
            setOpaque(false);
            setPreferredSize(new Dimension(100, 64));
            setBorder(new EmptyBorder(0, 32, 0, 28));
            add(title, BorderLayout.WEST);
            JPanel right = Ui.transparent(new FlowLayout(FlowLayout.RIGHT, 16, 14));
            toast.setFont(Theme.bold(12));
            toast.setForeground(Theme.SUCCESS);
            toast.setVisible(false);
            right.add(toast);
            right.add(date);
            right.add(bell);
            right.add(profile);
            add(right, BorderLayout.EAST);
        }

        @Override protected void paintComponent(Graphics g) {
            g.setColor(Theme.BORDER);
            g.fillRect(0, getHeight() - 1, getWidth(), 1);
        }

        public void refresh() {
            title.setText(pages.get(current).title());
            date.setText(Ui.longDate(ctx.today()));
            bell.repaint();
            profile.repaint();
            profile.revalidate();
        }

        public void toast(String message) {
            toast.setText("  " + message + "  ");
            toast.setVisible(true);
            if (toastTimer != null) toastTimer.stop();
            toastTimer = new Timer(3500, e -> toast.setVisible(false));
            toastTimer.setRepeats(false);
            toastTimer.start();
        }

        public String titleText() { return title.getText(); }

        public String dateText() { return date.getText(); }

        public String toastText() { return toast.isVisible() ? toast.getText().trim() : ""; }

        public int alertCount() { return ctx.planner().getDeadlineAlerts(ctx.today()).size(); }

        public String studentName() { return ctx.student().getName(); }

        /** The content of the notification popup: overdue and upcoming deadlines. */
        public JPanel buildAlertsPanel() {
            LocalDate today = ctx.today();
            JPanel p = Ui.vbox();
            p.setBackground(Theme.CARD);
            p.setOpaque(true);
            p.setBorder(new EmptyBorder(14, 16, 10, 16));
            List<StudyItem> alerts = ctx.planner().getDeadlineAlerts(today);
            Ui.addAll(p, Ui.heading("Deadline alerts"), Ui.vgap(6));
            if (alerts.isEmpty()) Ui.addAll(p, Rows.empty("Nothing is overdue or due within " + studybuddy.model.StudyPlanner.DEFAULT_ALERT_DAYS + " days."));
            for (StudyItem t : alerts) {
                boolean late = t.getDaysLeft(today) < 0;
                JLabel when = Ui.label(t.getDeadlineLabel(today), Theme.bold(12), late ? Theme.DANGER : Theme.WARNING);
                p.add(Rows.row(Rows.twoLines(t.getTitle(), Theme.TEXT, t.getSubjectName() + " · " + Ui.hours(t.getRemainingHours()) + " left", false), when));
            }
            p.setPreferredSize(new Dimension(340, p.getPreferredSize().height));
            return p;
        }

        private void showAlerts() {
            JPopupMenu menu = new JPopupMenu();
            menu.setBorder(new javax.swing.border.LineBorder(Theme.BORDER));
            menu.add(buildAlertsPanel());
            menu.show(bell, bell.getWidth() - 340, bell.getHeight() + 6);
        }

        private class BellButton extends JComponent {
            BellButton() {
                setPreferredSize(new Dimension(36, 36));
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                setToolTipText("Deadline alerts");
                addMouseListener(new MouseAdapter() {
                    @Override public void mouseClicked(MouseEvent e) { showAlerts(); }
                });
            }

            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.smooth(g);
                g2.setColor(Theme.SECONDARY_BG);
                g2.fillOval(0, 0, 35, 35);
                Icons.paint(g2, Icons.Kind.BELL, 9, 9, 18, Theme.TEXT_SECONDARY);
                int n = alertCount();
                if (n > 0) {
                    boolean late = !ctx.planner().getOverdueTasks(ctx.today()).isEmpty();
                    g2.setColor(late ? Theme.DANGER : Theme.WARNING);
                    g2.fillOval(20, 0, 16, 16);
                    g2.setColor(Theme.BG);
                    g2.setFont(Theme.bold(10));
                    String s = n > 9 ? "9+" : String.valueOf(n);
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(s, 28 - fm.stringWidth(s) / 2, 12);
                }
                g2.dispose();
            }
        }

        private class ProfileChip extends JComponent {
            ProfileChip() {
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                setToolTipText("Open settings");
                addMouseListener(new MouseAdapter() {
                    @Override public void mouseClicked(MouseEvent e) { AppShell.this.show(Nav.SETTINGS); }
                });
            }

            @Override public Dimension getPreferredSize() {
                FontMetrics fm = getFontMetrics(Theme.bold(13));
                return new Dimension(60 + fm.stringWidth(studentName()), 36);
            }

            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.smooth(g);
                g2.setColor(Theme.alpha(Theme.ACCENT, 40));
                g2.fillOval(0, 0, 35, 35);
                g2.setColor(Theme.ACCENT);
                g2.setFont(Theme.bold(14));
                String initial = studentName().isEmpty() ? "?" : studentName().substring(0, 1).toUpperCase();
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(initial, (36 - fm.stringWidth(initial)) / 2, (36 - fm.getHeight()) / 2 + fm.getAscent());
                g2.setFont(Theme.bold(13));
                g2.setColor(Theme.TEXT);
                fm = g2.getFontMetrics();
                g2.drawString(studentName(), 46, (36 - fm.getHeight()) / 2 + fm.getAscent());
                g2.dispose();
            }
        }
    }
}
