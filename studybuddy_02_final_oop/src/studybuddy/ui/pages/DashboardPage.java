package studybuddy.ui.pages;

import studybuddy.exception.StudyBuddyException;
import studybuddy.model.*;
import studybuddy.scheduling.ScheduleEntry;
import studybuddy.scheduling.StudySchedule;
import studybuddy.ui.*;
import studybuddy.ui.components.*;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;

/** Overview: statistics, today's plan, upcoming deadlines and recent sessions. All numbers come from the backend. */
public class DashboardPage extends Page {
    private final Consumer<Nav> navigate;

    public DashboardPage(AppContext ctx, Consumer<Nav> navigate) {
        super(ctx);
        this.navigate = navigate;
    }

    @Override public String title() { return "Dashboard"; }

    @Override public void refresh() {
        rebuild(() -> {
            StudyPlanner planner = ctx.planner();
            LocalDate today = ctx.today();
            body.add(header("Good day, " + ctx.student().getName(), "Here's your study overview."));

            JPanel stats = new JPanel(new GridLayout(1, 4, 16, 0));
            stats.setOpaque(false);
            StatCard hours = new StatCard("Total Study Hours", Icons.Kind.CLOCK, Theme.ACCENT);
            hours.set(String.format(Locale.ROOT, "%.1f", planner.getTotalStudyHours()), planner.getSessions().size() + " sessions logged");
            StatCard done = new StatCard("Completed Tasks", Icons.Kind.CHECK, Theme.SUCCESS);
            done.set(String.valueOf(planner.getCompletedTasks().size()), "of " + planner.getAllTasks().size() + " tasks");
            StatCard pending = new StatCard("Pending Tasks", Icons.Kind.TASKS, Theme.WARNING);
            pending.set(String.valueOf(planner.getPendingTasks(today).size()), Ui.hours(remainingHours(planner)) + " of study left");
            StatCard overdue = new StatCard("Overdue Tasks", Icons.Kind.WARNING, Theme.DANGER);
            overdue.set(String.valueOf(planner.getOverdueTasks(today).size()), planner.getOverdueTasks(today).isEmpty() ? "All caught up" : "Needs attention");
            stats.add(hours);
            stats.add(done);
            stats.add(pending);
            stats.add(overdue);
            stats.setAlignmentX(Component.LEFT_ALIGNMENT);
            body.add(stats);
            body.add(Ui.vgap(16));

            JPanel grid = new JPanel(new GridLayout(1, 2, 16, 0));
            grid.setOpaque(false);
            grid.add(todayCard(today));
            grid.add(deadlinesCard(today));
            grid.setAlignmentX(Component.LEFT_ALIGNMENT);
            body.add(grid);
            body.add(Ui.vgap(16));
            body.add(sessionsCard());
        });
    }

    private double remainingHours(StudyPlanner planner) {
        double total = 0;
        for (StudyItem t : planner.getUnfinishedTasks()) total += t.getRemainingHours();
        return total;
    }

    private Card cardWithTitle(String title, JComponent action, JPanel list) {
        Card card = new Card(20);
        JPanel head = Ui.transparent(new BorderLayout());
        head.add(Ui.heading(title), BorderLayout.WEST);
        if (action != null) head.add(action, BorderLayout.EAST);
        head.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 8, 0));
        card.add(head, BorderLayout.NORTH);
        JPanel wrap = Ui.transparent(new BorderLayout());
        wrap.add(list, BorderLayout.NORTH);
        card.add(wrap, BorderLayout.CENTER);
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        return card;
    }

    private JComponent linkButton(String text, Nav target) {
        DarkButton b = new DarkButton(text, DarkButton.Style.GHOST);
        b.addActionListener(e -> navigate.accept(target));
        return b;
    }

    // ------------------------------------------------------------------ today's schedule
    private Card todayCard(LocalDate today) {
        JPanel list = Ui.vbox();
        double planned = 0, studied = 0;
        try {
            StudySchedule schedule = ctx.scheduler().generate(ctx.planner(), today);
            for (ScheduleEntry e : schedule.getEntriesForDate(today)) {
                StudyItem task = ctx.planner().findTask(e.getTaskId());
                planned += e.getHours();
                JPanel right = Ui.hbox();
                right.add(Ui.label(Ui.hours(e.getHours()), Theme.bold(13), Theme.TEXT));
                right.add(Ui.hgap(12));
                right.add(new Pill(task.getPriorityLevel().getLabel(), Theme.priorityColor(task.getPriorityLevel()), task.getPriorityLevel() == Priority.CRITICAL));
                list.add(Rows.row(Rows.twoLines(e.getTaskTitle(), Theme.TEXT, e.getSubjectName() + " · " + task.getTaskType().getLabel(), false), right));
            }
            if (schedule.getEntriesForDate(today).isEmpty())
                list.add(Rows.empty(ctx.planner().getUnfinishedTasks().isEmpty() ? "Nothing to study. Add a task to get started." : "No study time is planned for today."));
        } catch (StudyBuddyException e) {
            list.add(Rows.empty("The schedule could not be generated: " + e.getMessage()));
        }
        // what was already studied today (completed work)
        Map<Integer, Double> doneToday = new LinkedHashMap<>();
        for (StudySession s : ctx.planner().getSessionsByDate(today)) doneToday.merge(s.getTask().getId(), s.getHours(), Double::sum);
        for (Map.Entry<Integer, Double> e : doneToday.entrySet()) {
            try {
                StudyItem t = ctx.planner().findTask(e.getKey());
                studied += e.getValue();
                list.add(Rows.row(Rows.twoLines(t.getTitle(), Theme.TEXT_SECONDARY, t.getSubjectName() + " · studied " + Ui.hours(e.getValue()) + " today", true),
                        new Pill("Done", Theme.SUCCESS)));
            } catch (StudyBuddyException ignored) { /* session of a task that no longer exists */ }
        }
        String title = "Today's Study Schedule";
        Card card = cardWithTitle(title, linkButton("Full schedule", Nav.SCHEDULE), list);
        if (planned > 0 || studied > 0)
            card.add(Ui.muted(Ui.hours(planned) + " still planned · " + Ui.hours(studied) + " studied"), BorderLayout.SOUTH);
        return card;
    }

    // ------------------------------------------------------------------ upcoming deadlines
    private Card deadlinesCard(LocalDate today) {
        JPanel list = Ui.vbox();
        int shown = 0;
        for (StudyItem t : ctx.planner().getTasksByDeadline()) {
            if (!t.isUnfinished()) continue;
            if (shown++ == 6) break;
            long days = t.getDaysLeft(today);
            boolean late = days < 0, urgent = days <= StudyPlanner.DEFAULT_ALERT_DAYS;
            Color c = late ? Theme.DANGER : urgent ? Theme.WARNING : Theme.TEXT_SECONDARY;
            JPanel right = Ui.hbox();
            if (urgent) {
                right.add(new JLabel(Icons.get(Icons.Kind.WARNING, 14, c)));
                right.add(Ui.hgap(6));
            }
            right.add(Ui.label(t.getDeadlineLabel(today), Theme.bold(12), c));
            list.add(Rows.row(Rows.twoLines(t.getTitle(), Theme.TEXT, t.getSubjectName() + " · " + t.getTaskType().getLabel() + " · " + Ui.shortDate(t.getDeadline()), false), right));
        }
        if (shown == 0) list.add(Rows.empty("No upcoming deadlines."));
        return cardWithTitle("Upcoming Deadlines", linkButton("All tasks", Nav.TASKS), list);
    }

    // ------------------------------------------------------------------ recent sessions
    private Card sessionsCard() {
        JPanel list = Ui.vbox();
        List<StudySession> sessions = new ArrayList<>(ctx.planner().getSessions());
        sessions.sort(Comparator.comparing(StudySession::getDate).thenComparingInt(StudySession::getId).reversed());
        for (int i = 0; i < Math.min(5, sessions.size()); i++) {
            StudySession s = sessions.get(i);
            JPanel right = Ui.hbox();
            right.add(Ui.label(Ui.shortDate(s.getDate()), Theme.font(12), Theme.TEXT_SECONDARY));
            right.add(Ui.hgap(16));
            right.add(Ui.label(Ui.hours(s.getHours()), Theme.bold(13), Theme.ACCENT));
            list.add(Rows.row(Rows.twoLines(s.getTask().getTitle(), Theme.TEXT, s.getSubjectName() + (s.getNotes().isEmpty() ? "" : " · " + s.getNotes()), false), right));
        }
        if (sessions.isEmpty()) list.add(Rows.empty("No study sessions yet. Log one on the Study Sessions page."));
        return cardWithTitle("Recent Study Sessions", linkButton("All sessions", Nav.SESSIONS), list);
    }
}
