package studybuddy.ui.pages;

import studybuddy.exception.StudyBuddyException;
import studybuddy.model.*;
import studybuddy.scheduling.*;
import studybuddy.ui.*;
import studybuddy.ui.components.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

/** The generated study plan as a week view. Everything comes from the backend's PriorityScheduler. */
public class SchedulePage extends Page {
    private final DarkTextField hoursField = new DarkTextField().placeholder("e.g. 4");
    private final JLabel error = Ui.errorLabel();
    { error.setVisible(false); }
    private final JLabel weekLabel = Ui.heading("");
    private final JPanel summary = Ui.transparent(new GridLayout(1, 4, 12, 0));
    private final JPanel weekGrid = new JPanel(new GridLayout(1, 7, 10, 0));
    private final JPanel attention = Ui.vbox();
    private LocalDate viewStart;
    private StudySchedule schedule;

    public SchedulePage(AppContext ctx) {
        super(ctx);
        viewStart = ctx.today();
        weekGrid.setOpaque(false);

        DarkButton apply = new DarkButton("Set hours", DarkButton.Style.SECONDARY, Icons.Kind.CLOCK);
        DarkButton generate = new DarkButton("Generate schedule", DarkButton.Style.PRIMARY, Icons.Kind.REFRESH);
        apply.addActionListener(e -> applyHours());
        generate.addActionListener(e -> { generate(); ctx.toast("Schedule generated"); });
        hoursField.setPreferredSize(new Dimension(90, 38));
        JPanel controls = Ui.transparent(new FlowLayout(FlowLayout.LEFT, 10, 0));
        controls.add(Ui.muted("Study hours available per day"));
        controls.add(hoursField);
        controls.add(apply);
        controls.add(generate);
        Card controlCard = new Card(16);
        JPanel controlBox = Ui.vbox();
        Ui.addAll(controlBox, controls, error);
        controlCard.add(controlBox, BorderLayout.CENTER);
        controlCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        DarkButton prev = new DarkButton("", DarkButton.Style.SECONDARY, Icons.Kind.ARROW_LEFT);
        DarkButton next = new DarkButton("", DarkButton.Style.SECONDARY, Icons.Kind.ARROW_RIGHT);
        DarkButton today = new DarkButton("Today", DarkButton.Style.SECONDARY);
        prev.addActionListener(e -> shift(-7));
        next.addActionListener(e -> shift(7));
        today.addActionListener(e -> { viewStart = ctx.today(); render(); });
        JPanel nav = Ui.transparent(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        nav.add(prev);
        nav.add(today);
        nav.add(next);
        JPanel weekHead = Ui.transparent(new BorderLayout());
        weekHead.add(weekLabel, BorderLayout.WEST);
        weekHead.add(nav, BorderLayout.EAST);
        weekHead.setAlignmentX(Component.LEFT_ALIGNMENT);
        summary.setAlignmentX(Component.LEFT_ALIGNMENT);
        weekGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        attention.setAlignmentX(Component.LEFT_ALIGNMENT);

        Ui.addAll(body, header("Study Schedule", "A day-by-day plan built from your task priorities and available hours."),
                controlCard, Ui.vgap(16), summary, Ui.vgap(22), weekHead, Ui.vgap(12), weekGrid, Ui.vgap(22), attention);
    }

    @Override public String title() { return "Study Schedule"; }

    // ----- test hooks -----
    public StudySchedule schedule() { return schedule; }
    public DarkTextField hoursField() { return hoursField; }
    public LocalDate viewStart() { return viewStart; }
    public String errorText() { return error.getText().trim(); }
    public JPanel weekGrid() { return weekGrid; }

    @Override public void refresh() {
        if (!hoursField.isFocusOwner()) hoursField.setText(trim(ctx.planner().getDailyAvailableHours()));
        generate();
    }

    private static String trim(double v) { return v == Math.rint(v) ? String.valueOf((long) v) : String.format(Locale.ROOT, "%.1f", v); }

    private void shift(int days) {
        LocalDate candidate = viewStart.plusDays(days);
        viewStart = candidate.isBefore(ctx.today()) ? ctx.today() : candidate;
        render();
    }

    public void applyHours() {
        try {
            ctx.planner().setDailyAvailableHours(Fields.parseNumber(hoursField.getText(), "Study hours per day"));
            Ui.setError(error, null);
            ctx.dataChanged();
            ctx.toast("Daily study hours saved");
        } catch (StudyBuddyException e) {
            Ui.setError(error, e.getMessage());
        }
    }

    /** Asks the existing scheduler for a fresh plan. */
    public void generate() {
        try {
            schedule = ctx.scheduler().generate(ctx.planner(), ctx.today());
            Ui.setError(error, null);
        } catch (StudyBuddyException e) {
            schedule = null;
            Ui.setError(error, e.getMessage());
        }
        render();
    }

    private void render() {
        weekGrid.removeAll();
        summary.removeAll();
        attention.removeAll();
        LocalDate end = viewStart.plusDays(6);
        weekLabel.setText(Ui.shortDate(viewStart) + "  –  " + Ui.shortDate(end));
        if (schedule != null) {
            summaryCard("Planned study", Ui.hours(schedule.getTotalScheduledHours()), "across " + schedule.getScheduledDates().size() + " days");
            summaryCard("Plan ends", schedule.isEmpty() ? "-" : Ui.shortDate(schedule.getEndDate()), "last study day");
            summaryCard("Hours per day", Ui.hours(ctx.planner().getDailyAvailableHours()), "default capacity");
            int risk = schedule.getWarnings().size();
            summaryCard("Tasks at risk", String.valueOf(risk), risk == 0 ? "all on track" : "may miss deadlines");
            for (int i = 0; i < 7; i++) weekGrid.add(dayCard(viewStart.plusDays(i)));
            buildAttention();
        }
        body.revalidate();
        body.repaint();
    }

    private void summaryCard(String caption, String value, String note) {
        Card c = new Card(16);
        JPanel p = Ui.vbox();
        Ui.addAll(p, Ui.muted(caption), Ui.vgap(4), Ui.label(value, Theme.bold(22), Theme.TEXT), Ui.vgap(2), Ui.muted(note));
        c.add(p, BorderLayout.CENTER);
        summary.add(c);
    }

    private JComponent dayCard(LocalDate day) {
        boolean today = day.equals(ctx.today());
        Card card = new Card(today ? Theme.mix(Theme.CARD, Theme.ACCENT, 0.07f) : Theme.CARD, 12);
        JPanel box = Ui.vbox();
        JPanel head = Ui.hbox();
        head.add(Ui.label(day.getDayOfWeek().toString().substring(0, 3), Theme.bold(11), today ? Theme.ACCENT : Theme.TEXT_SECONDARY));
        head.add(Box.createHorizontalGlue());
        head.add(Ui.label(String.valueOf(day.getDayOfMonth()), Theme.bold(16), today ? Theme.ACCENT : Theme.TEXT));
        double planned = schedule.getScheduledHours(day), capacity = schedule.getAvailableHours(day);
        Ui.addAll(box, head, Ui.vgap(4), Ui.muted(Ui.hours(planned) + " of " + Ui.hours(capacity)), Ui.vgap(6), new CapacityBar(planned, capacity), Ui.vgap(10));
        for (ScheduleEntry e : schedule.getEntriesForDate(day)) {
            box.add(new EntryBlock(e));
            box.add(Ui.vgap(6));
        }
        if (schedule.getEntriesForDate(day).isEmpty()) Ui.addAll(box, Ui.muted(capacity <= 0 ? "No study time" : "Free"));
        for (StudyItem t : ctx.planner().getUnfinishedTasks()) {
            if (!t.getDeadline().equals(day)) continue;
            JPanel due = Ui.hbox();
            due.add(new JLabel(Icons.get(Icons.Kind.FLAG, 13, Theme.WARNING)));
            due.add(Ui.hgap(5));
            due.add(Ui.label("Due: " + t.getTitle(), Theme.font(11), Theme.WARNING));
            Ui.addAll(box, Ui.vgap(4), due);
        }
        card.add(box, BorderLayout.NORTH);
        return card;
    }

    private void buildAttention() {
        Card card = new Card(20);
        JPanel list = Ui.vbox();
        for (TaskForecast f : schedule.getForecasts()) {
            if (f.isOnTrack()) continue;
            boolean impossible = f.getFeasibility() == Feasibility.IMPOSSIBLE;
            list.add(Rows.row(Ui.wrapped(f.getMessage(), Theme.TEXT, 640), new Pill(f.getFeasibility().getLabel(), impossible ? Theme.DANGER : Theme.WARNING)));
        }
        for (StudyItem t : ctx.planner().getUnfinishedTasks()) {
            if (!schedule.getEntriesForTask(t.getId()).isEmpty()) continue;
            String why = t.getRemainingHours() <= 0 ? "no study hours are left on it. Mark it completed if you are done."
                    : "its " + Ui.hours(t.getRemainingHours()) + " could not be placed within " + ctx.scheduler().getMaxDays() + " days.";
            list.add(Rows.row(Ui.wrapped("\"" + t.getTitle() + "\" is not scheduled: " + why, Theme.TEXT_SECONDARY, 640), new Pill("Not scheduled", Theme.TEXT_SECONDARY)));
        }
        if (list.getComponentCount() == 0) list.add(Rows.empty("All tasks can be completed before their deadlines."));
        JPanel head = Ui.transparent(new BorderLayout());
        head.add(Ui.heading("Needs attention"), BorderLayout.WEST);
        head.setBorder(new EmptyBorder(0, 0, 8, 0));
        JPanel wrap = Ui.transparent(new BorderLayout());
        wrap.add(list, BorderLayout.NORTH);
        card.add(head, BorderLayout.NORTH);
        card.add(wrap, BorderLayout.CENTER);
        attention.add(card);
    }

    public List<String> attentionTexts() {
        return schedule == null ? List.of() : schedule.getWarnings();
    }

    /** A thin bar showing how much of the day's capacity is planned. */
    private static class CapacityBar extends JComponent {
        private final double used, capacity;

        CapacityBar(double used, double capacity) {
            this.used = used;
            this.capacity = capacity;
            setPreferredSize(new Dimension(10, 6));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 6));
            setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.smooth(g);
            g2.setColor(Theme.SECONDARY_BG);
            g2.fillRoundRect(0, 0, getWidth(), 6, 6, 6);
            if (capacity > 0 && used > 0) {
                g2.setColor(Theme.ACCENT);
                g2.fillRoundRect(0, 0, (int) Math.min(getWidth(), Math.round(getWidth() * used / capacity)), 6, 6, 6);
            }
            g2.dispose();
        }
    }

    /** One study block in a day column. */
    private class EntryBlock extends JPanel {
        private final Color accent;

        EntryBlock(ScheduleEntry e) {
            super(new BorderLayout(0, 2));
            accent = e.isLate() ? Theme.DANGER : Theme.ACCENT;
            setOpaque(false);
            setBorder(new EmptyBorder(8, 12, 8, 8));
            JLabel title = Ui.label(e.getTaskTitle(), Theme.font(12), Theme.TEXT);
            JLabel sub = Ui.label(e.getSubjectName() + (e.isLate() ? " · after deadline" : ""), Theme.font(11), e.isLate() ? Theme.DANGER : Theme.TEXT_SECONDARY);
            JPanel text = Ui.vbox();
            Ui.addAll(text, title, sub);
            add(text, BorderLayout.CENTER);
            add(Ui.label(Ui.hours(e.getHours()), Theme.bold(12), accent), BorderLayout.EAST);
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setToolTipText(e.getTaskTitle() + " (" + e.getSubjectName() + ") - " + Ui.hours(e.getHours()) + (e.isLate() ? ", after the deadline" : ""));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, getPreferredSize().height));
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.smooth(g);
            g2.setColor(Theme.SECONDARY_BG);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            g2.setColor(accent);
            g2.fillRoundRect(0, 6, 3, getHeight() - 12, 3, 3);
            g2.dispose();
        }
    }
}
