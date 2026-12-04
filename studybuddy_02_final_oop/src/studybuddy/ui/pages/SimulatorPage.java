package studybuddy.ui.pages;

import studybuddy.exception.InvalidInputException;
import studybuddy.exception.StudyBuddyException;
import studybuddy.model.*;
import studybuddy.scheduling.*;
import studybuddy.simulation.*;
import studybuddy.simulation.ImpactAnalysis.TaskImpact;
import studybuddy.ui.*;
import studybuddy.ui.components.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.time.LocalDate;
import java.util.*;
import java.util.List;

/**
 * The What-If Simulator. It calls WhatIfSimulator.simulate(...) (which only works on copies) and shows the
 * original and simulated schedules side by side. The real plan changes only after the student confirms "Apply".
 */
public class SimulatorPage extends Page {
    private final DarkComboBox<Option<ScenarioType>> scenarioBox = new DarkComboBox<>();
    private final JLabel scenarioInfo = Ui.muted("");
    private final CardLayout inputCards = new CardLayout();
    private final JPanel inputs = new JPanel(inputCards);

    private final DateField skipDate = new DateField("Day to skip");
    private final DateField reduceFrom = new DateField("Reduce from");
    private final DateField reduceTo = new DateField("Reduce to");
    private final DarkTextField reduceHours = new DarkTextField("2").placeholder("e.g. 2");
    private final DateField increaseFrom = new DateField("Increase from");
    private final DateField increaseTo = new DateField("Increase to");
    private final DarkTextField increaseHours = new DarkTextField("2").placeholder("e.g. 2");
    private final DarkComboBox<Option<StudyItem>> postponeTask = new DarkComboBox<>();
    private final DateField postponeDate = new DateField("Do not start before");
    private final DarkComboBox<Option<Subject>> subjectBox = new DarkComboBox<>();
    private final DarkTextField shareField = new DarkTextField("70").placeholder("1 - 100");

    private final JLabel error = Ui.errorLabel();
    private final JPanel results = Ui.vbox();
    private SimulationResult last;
    private int outcomeIndex = 1;
    private String appliedNote;

    public SimulatorPage(AppContext ctx) {
        super(ctx);
        error.setVisible(false);
        LocalDate t = ctx.today();
        skipDate.setDate(t.plusDays(1));
        reduceFrom.setDate(t);
        reduceTo.setDate(t.plusDays(2));
        increaseFrom.setDate(t);
        increaseTo.setDate(t.plusDays(2));
        postponeDate.setDate(t.plusDays(3));

        scenarioBox.addItem(new Option<>(ScenarioType.SKIP_DAY, "Skip a Study Day"));
        scenarioBox.addItem(new Option<>(ScenarioType.REDUCE_HOURS, "Reduce Available Study Hours"));
        scenarioBox.addItem(new Option<>(ScenarioType.INCREASE_HOURS, "Increase Available Study Hours"));
        scenarioBox.addItem(new Option<>(ScenarioType.POSTPONE_TASK, "Postpone a Task"));
        scenarioBox.addItem(new Option<>(ScenarioType.PRIORITIZE_SUBJECT, "Adjust Study Time for a Subject"));
        scenarioBox.addActionListener(e -> showScenarioInputs());

        inputs.setOpaque(false);
        inputs.add(row(Ui.field("Day to skip", skipDate)), ScenarioType.SKIP_DAY.name());
        inputs.add(row(Ui.field("From", reduceFrom), Ui.field("To", reduceTo), Ui.field("Hours LESS per day", reduceHours)), ScenarioType.REDUCE_HOURS.name());
        inputs.add(row(Ui.field("From", increaseFrom), Ui.field("To", increaseTo), Ui.field("Extra hours per day", increaseHours)), ScenarioType.INCREASE_HOURS.name());
        inputs.add(row(Ui.field("Task", postponeTask), Ui.field("Do not start before", postponeDate)), ScenarioType.POSTPONE_TASK.name());
        inputs.add(row(Ui.field("Subject", subjectBox), Ui.field("Share of each day (%)", shareField)), ScenarioType.PRIORITIZE_SUBJECT.name());

        DarkButton run = new DarkButton("Run simulation", DarkButton.Style.PRIMARY, Icons.Kind.PLAY);
        run.addActionListener(e -> runSimulation());

        Card form = new Card(22);
        JPanel box = Ui.vbox();
        JPanel scenarioRow = Ui.hbox();
        JPanel scenarioField = Ui.field("Choose a scenario", scenarioBox);
        scenarioField.setMaximumSize(new Dimension(340, scenarioField.getPreferredSize().height));
        scenarioRow.add(scenarioField);
        scenarioRow.add(Ui.hgap(16));
        JPanel info = Ui.vbox();
        Ui.addAll(info, Ui.vgap(22), scenarioInfo);
        scenarioRow.add(info);
        scenarioRow.add(Box.createHorizontalGlue());
        scenarioRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        inputs.setAlignmentX(Component.LEFT_ALIGNMENT);
        Ui.addAll(box, Ui.heading("What if..."), Ui.vgap(4), Ui.muted("Try a change and see its effect. Nothing is changed in your real plan until you apply it."), Ui.vgap(18),
                scenarioRow, Ui.vgap(16), inputs, Ui.vgap(8), error, Ui.vgap(6), run);
        form.add(box, BorderLayout.NORTH);
        form.setAlignmentX(Component.LEFT_ALIGNMENT);
        results.setAlignmentX(Component.LEFT_ALIGNMENT);
        Ui.addAll(body, header("What-If Simulator", "Test a change to your study plan before you commit to it."), form, Ui.vgap(18), results);
        showScenarioInputs();
    }

    private JPanel row(JComponent... fields) {
        JPanel p = new JPanel(new GridLayout(1, 3, 14, 0));
        p.setOpaque(false);
        for (JComponent f : fields) p.add(f);
        for (int i = fields.length; i < 3; i++) p.add(Box.createGlue());
        JPanel wrap = Ui.transparent(new BorderLayout());
        wrap.add(p, BorderLayout.NORTH);
        return wrap;
    }

    @Override public String title() { return "What-If Simulator"; }

    // ----- test hooks -----
    public DarkComboBox<Option<ScenarioType>> scenarioBox() { return scenarioBox; }
    public DateField skipDate() { return skipDate; }
    public DateField reduceFrom() { return reduceFrom; }
    public DateField reduceTo() { return reduceTo; }
    public DarkTextField reduceHours() { return reduceHours; }
    public DateField increaseFrom() { return increaseFrom; }
    public DateField increaseTo() { return increaseTo; }
    public DarkTextField increaseHours() { return increaseHours; }
    public DarkComboBox<Option<StudyItem>> postponeTask() { return postponeTask; }
    public DateField postponeDate() { return postponeDate; }
    public DarkComboBox<Option<Subject>> subjectBox() { return subjectBox; }
    public DarkTextField shareField() { return shareField; }
    public SimulationResult lastResult() { return last; }
    public String errorText() { return error.getText().trim(); }
    public int outcomeIndex() { return outcomeIndex; }
    public String appliedNote() { return appliedNote; }
    public JPanel resultsPanel() { return results; }

    public void selectScenario(ScenarioType type) {
        for (int i = 0; i < scenarioBox.getItemCount(); i++) if (scenarioBox.getItemAt(i).value() == type) scenarioBox.setSelectedIndex(i);
    }

    public void selectOutcome(int index) {
        outcomeIndex = index;
        showResults();
    }

    private ScenarioType selectedType() { return scenarioBox.getItemAt(scenarioBox.getSelectedIndex()).value(); }

    private void showScenarioInputs() {
        ScenarioType type = selectedType();
        inputCards.show(inputs, type.name());
        switch (type) {
            case SKIP_DAY: scenarioInfo.setText("Zero study hours on one day. What moves, and what slips?"); break;
            case REDUCE_HOURS: scenarioInfo.setText("Fewer study hours per day over a period."); break;
            case INCREASE_HOURS: scenarioInfo.setText("Extra study hours per day over a period."); break;
            case POSTPONE_TASK: scenarioInfo.setText("Do not start a task before a later date."); break;
            default: scenarioInfo.setText("Give one subject a bigger share of every day.");
        }
    }

    @Override public void refresh() {
        Integer keepTask = postponeTask.getSelectedItem() == null ? null : postponeTask.getItemAt(postponeTask.getSelectedIndex()).value().getId();
        postponeTask.removeAllItems();
        for (StudyItem t : ctx.planner().getUnfinishedTasks()) {
            postponeTask.addItem(new Option<>(t, t.getTitle() + "  ·  " + t.getSubjectName()));
            if (keepTask != null && t.getId() == keepTask) postponeTask.setSelectedIndex(postponeTask.getItemCount() - 1);
        }
        Integer keepSubject = subjectBox.getSelectedItem() == null ? null : subjectBox.getItemAt(subjectBox.getSelectedIndex()).value().getId();
        subjectBox.removeAllItems();
        for (Subject s : ctx.planner().getAllSubjects()) {
            subjectBox.addItem(new Option<>(s, s.getName()));
            if (keepSubject != null && s.getId() == keepSubject) subjectBox.setSelectedIndex(subjectBox.getItemCount() - 1);
        }
        if (last != null) {                                      // keep the results in step with the current data
            try { last = ctx.simulator().simulate(last.getScenario(), ctx.today()); } catch (StudyBuddyException e) { last = null; }
        }
        showResults();
    }

    // ------------------------------------------------------------------ running
    private SimulationScenario buildScenario() throws StudyBuddyException {
        switch (selectedType()) {
            case SKIP_DAY:
                return SimulationScenario.skipDay(skipDate.getDate());
            case REDUCE_HOURS:
                return SimulationScenario.reduceHours(reduceFrom.getDate(), reduceTo.getDate(), Fields.parseNumber(reduceHours.getText(), "Hours per day"));
            case INCREASE_HOURS:
                return SimulationScenario.increaseHours(increaseFrom.getDate(), increaseTo.getDate(), Fields.parseNumber(increaseHours.getText(), "Hours per day"));
            case POSTPONE_TASK:
                if (postponeTask.getItemCount() == 0) throw new InvalidInputException("There is no unfinished task to postpone.");
                return SimulationScenario.postponeTask(postponeTask.getItemAt(postponeTask.getSelectedIndex()).value().getId(), postponeDate.getDate());
            default:
                if (subjectBox.getItemCount() == 0) throw new InvalidInputException("Add a subject first.");
                return SimulationScenario.prioritizeSubject(subjectBox.getItemAt(subjectBox.getSelectedIndex()).value().getId(),
                        Fields.parseNumber(shareField.getText(), "Share of each day"));
        }
    }

    /** Runs the scenario with the existing WhatIfSimulator. This never changes the real plan. */
    public void runSimulation() {
        try {
            last = ctx.simulator().simulate(buildScenario(), ctx.today());
            outcomeIndex = 1;
            appliedNote = null;
            Ui.setError(error, null);
            showResults();
        } catch (StudyBuddyException e) {
            Ui.setError(error, e.getMessage());
        }
    }

    public void runAnother() {
        last = null;
        appliedNote = null;
        showResults();
        body.scrollRectToVisible(new Rectangle(0, 0, 10, 10));
    }

    /** Makes the simulated scenario part of the real plan, after the student confirms. */
    public boolean applyToPlan() {
        if (last == null) return false;
        String text = "This changes your actual study plan: \"" + last.getScenarioDescription() + "\". Your schedule will be regenerated and the change is saved. "
                + "You can remove it later in Settings.";
        if (!ctx.ui().confirm("Apply changes to your study plan?", text, "Apply changes", false)) return false;
        String description = last.getScenarioDescription();
        if (!ctx.perform(() -> ctx.simulator().applyToPlan(last))) return false;
        last = null;
        appliedNote = "Applied: " + description + ". Your schedule now includes this change. You can review or remove it in Settings.";
        ctx.dataChanged();
        ctx.toast("Changes applied to your study plan");
        return true;
    }

    // ------------------------------------------------------------------ results
    private void showResults() {
        results.removeAll();
        if (last == null) {
            if (appliedNote != null) {
                Card c = new Card(18);
                c.add(Ui.label(appliedNote, Theme.font(13), Theme.SUCCESS), BorderLayout.CENTER);
                c.setAlignmentX(Component.LEFT_ALIGNMENT);
                results.add(c);
            }
            results.revalidate();
            results.repaint();
            return;
        }
        OutcomeType type = OutcomeType.values()[outcomeIndex];
        SimulationResult.OutcomeResult outcome = last.getOutcome(type);
        ImpactAnalysis a = outcome.getAnalysis();

        // header + actions
        Card head = new Card(20);
        JPanel text = Ui.vbox();
        Ui.addAll(text, Ui.muted("SIMULATION RESULTS"), Ui.vgap(4), Ui.label(last.getScenarioDescription(), Theme.bold(17), Theme.TEXT), Ui.vgap(4),
                Ui.muted("Your actual study plan has not been changed."));
        DarkButton another = new DarkButton("Run Another Simulation", DarkButton.Style.SECONDARY, Icons.Kind.REFRESH);
        DarkButton apply = new DarkButton("Apply Changes to Actual Study Plan", DarkButton.Style.PRIMARY, Icons.Kind.CHECK);
        another.addActionListener(e -> runAnother());
        apply.addActionListener(e -> applyToPlan());
        JPanel buttons = Ui.transparent(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.add(another);
        buttons.add(apply);
        head.add(text, BorderLayout.CENTER);
        head.add(buttons, BorderLayout.EAST);
        put(head);

        // outcome switch
        SegmentedControl seg = new SegmentedControl(outcomeIndex, "Optimistic", "Expected", "Pessimistic");
        seg.onChange(i -> { outcomeIndex = i; showResults(); });
        JPanel segRow = Ui.hbox();
        segRow.add(seg);
        segRow.add(Ui.hgap(14));
        segRow.add(Ui.muted(String.format(Locale.ROOT, "%s (task hours x%.2f)", type.getMeaning(), outcome.getMultiplier())));
        segRow.add(Box.createHorizontalGlue());
        put(Box.createVerticalStrut(16));
        put(segRow);
        put(Box.createVerticalStrut(16));

        // metrics
        JPanel metrics = new JPanel(new GridLayout(1, 4, 16, 0));
        metrics.setOpaque(false);
        StatCard hours = new StatCard("Available study hours", Icons.Kind.CLOCK, Theme.ACCENT);
        hours.set(String.format(Locale.ROOT, "%.1f → %.1f", a.getOriginalAvailableHours(), a.getSimulatedAvailableHours()),
                String.format(Locale.ROOT, "%+.1fh until %s", a.getAvailableHoursChange(), Ui.compactDate(a.getWindowEnd())));
        StatCard workload = new StatCard("Remaining workload", Icons.Kind.TASKS, Theme.WARNING);
        workload.set(Ui.hours(a.getSimulatedWorkload()), a.getTaskImpacts().size() + " tasks to study for");
        int riskBefore = a.getBaselineDelayedCount() + a.getBaselineImpossibleCount(), riskAfter = a.getDelayed().size() + a.getImpossible().size();
        StatCard risk = new StatCard("Tasks at risk", Icons.Kind.WARNING, riskAfter > riskBefore ? Theme.DANGER : Theme.SUCCESS);
        risk.set(riskBefore + " → " + riskAfter, "on track: " + a.getBaselineOnTrackCount() + " → " + a.getOnTrack().size());
        StatCard conflicts = new StatCard("Deadline conflicts", Icons.Kind.FLAG, a.getDeadlineConflicts().size() > a.getBaselineConflictCount() ? Theme.DANGER : Theme.SUCCESS);
        conflicts.set(a.getBaselineConflictCount() + " → " + a.getDeadlineConflicts().size(), "fully booked days: " + a.getBaselineOverloadedDayCount() + " → " + a.getOverloadedDays().size());
        metrics.add(hours);
        metrics.add(workload);
        metrics.add(risk);
        metrics.add(conflicts);
        put(metrics);
        put(Box.createVerticalStrut(16));

        put(comparisonCard(outcome));
        put(Box.createVerticalStrut(16));
        put(completionCard(a));
        put(Box.createVerticalStrut(16));
        JPanel two = new JPanel(new GridLayout(1, 2, 16, 0));
        two.setOpaque(false);
        two.add(delaysCard(a));
        two.add(affectedCard(a));
        two.setAlignmentX(Component.LEFT_ALIGNMENT);
        results.add(two);
        put(Box.createVerticalStrut(16));
        put(impactCard(a));
        results.revalidate();
        results.repaint();
        body.revalidate();
    }

    private void put(Component c) {
        if (c instanceof JComponent) ((JComponent) c).setAlignmentX(Component.LEFT_ALIGNMENT);
        results.add(c);
    }

    private Card card(String title, String subtitle, JComponent content) {
        Card c = new Card(22);
        JPanel box = Ui.vbox();
        Ui.addAll(box, Ui.heading(title));
        if (subtitle != null) Ui.addAll(box, Ui.vgap(2), Ui.muted(subtitle));
        Ui.addAll(box, Ui.vgap(10), content);
        c.add(box, BorderLayout.NORTH);
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        return c;
    }

    // ----- original vs simulated schedule -----
    private static class Day {
        final LocalDate date;
        final List<String> original, simulated;
        final boolean changed;
        Day(LocalDate date, List<String> original, List<String> simulated) {
            this.date = date;
            this.original = original;
            this.simulated = simulated;
            this.changed = !original.equals(simulated);
        }
    }

    private static class CompareModel extends AbstractTableModel {
        final List<Day> days = new ArrayList<>();
        @Override public int getRowCount() { return days.size(); }
        @Override public int getColumnCount() { return 3; }
        @Override public String getColumnName(int c) { return new String[]{"Date", "Original schedule", "Simulated schedule"}[c]; }
        @Override public Object getValueAt(int r, int c) { return days.get(r); }
    }

    private static class CompareCell extends JComponent implements TableCellRenderer {
        private Day day;
        private int col;

        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean focus, int row, int column) {
            day = (Day) v;
            col = column;
            return this;
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.smooth(g);
            g2.setColor(day.changed && col == 2 ? Theme.mix(Theme.CARD, Theme.ACCENT, 0.12f) : Theme.CARD);
            g2.fillRect(0, 0, getWidth(), getHeight());
            List<String> lines = col == 0 ? List.of(Ui.shortDate(day.date)) : col == 1 ? day.original : day.simulated;
            if (lines.isEmpty()) lines = List.of("-");
            boolean empty = col != 0 && (col == 1 ? day.original : day.simulated).isEmpty();
            g2.setFont(col == 0 ? Theme.bold(12) : Theme.font(12));
            g2.setColor(empty ? Theme.TEXT_SECONDARY : col == 0 ? (day.changed ? Theme.ACCENT : Theme.TEXT) : Theme.TEXT);
            FontMetrics fm = g2.getFontMetrics();
            int y = 14 + fm.getAscent() - 2;
            for (String line : lines) {
                g2.drawString(line, 12, y);
                y += 18;
            }
            g2.setColor(Theme.alpha(Theme.BORDER, 170));
            g2.fillRect(0, getHeight() - 1, getWidth(), 1);
            g2.dispose();
        }
    }

    private JComponent comparisonCard(SimulationResult.OutcomeResult o) {
        StudySchedule original = o.getOriginalSchedule(), simulated = o.getSimulatedSchedule();
        LocalDate start = last.getStartDate();
        LocalDate end = original.getEndDate().isAfter(simulated.getEndDate()) ? original.getEndDate() : simulated.getEndDate();
        CompareModel model = new CompareModel();
        for (LocalDate d = start; !d.isAfter(end) && model.days.size() < 28; d = d.plusDays(1))
            model.days.add(new Day(d, lines(original, d), lines(simulated, d)));
        JTable table = new JTable(model);
        Tables.style(table);
        Tables.widths(table, 120, 400, 400);
        CompareCell cell = new CompareCell();
        for (int c = 0; c < 3; c++) table.getColumnModel().getColumn(c).setCellRenderer(cell);
        for (int r = 0; r < model.days.size(); r++) {
            Day d = model.days.get(r);
            table.setRowHeight(r, Math.max(44, 22 + 18 * Math.max(1, Math.max(d.original.size(), d.simulated.size()))));
        }
        int changed = 0;
        for (Day d : model.days) if (d.changed) changed++;
        JComponent panel = Tables.panel(table);
        if (model.days.isEmpty()) panel = Rows.empty("Nothing is scheduled.");
        return card("Original vs simulated schedule", changed + " of " + model.days.size() + " days change. Highlighted rows are different in the simulation.", panel);
    }

    private List<String> lines(StudySchedule s, LocalDate day) {
        List<String> lines = new ArrayList<>();
        for (ScheduleEntry e : s.getEntriesForDate(day))
            lines.add(e.getTaskTitle() + "  " + Ui.hours(e.getHours()) + (e.isLate() ? "  (after deadline)" : ""));
        if (lines.isEmpty() && s.getAvailableHours(day) <= 0) lines.add("Day off (0h)");
        return lines;
    }

    // ----- completion date changes -----
    private JComponent completionCard(ImpactAnalysis a) {
        List<TaskImpact> affected = a.getAffectedTasks();
        if (affected.isEmpty()) return card("Changes in task completion dates", null, Rows.empty("No task finishes on a different day."));
        DefaultTableModel m = Tables.readOnly("Task", "Subject", "Original finish", "Simulated finish", "Change", "Verdict");
        for (TaskImpact t : affected) {
            String change = t.getShiftDays() == null ? "-" : t.getShiftDays() == 0 ? "same day" : (t.getShiftDays() > 0 ? "+" : "") + t.getShiftDays() + (Math.abs(t.getShiftDays()) == 1 ? " day" : " days");
            m.addRow(new Object[]{t.getTitle(), t.getSubjectName(), finish(t.getFinishBefore()), finish(t.getFinishAfter()), change,
                    t.getBefore() == t.getAfter() ? t.getAfter().getLabel() : t.getBefore().getLabel() + " → " + t.getAfter().getLabel()});
        }
        JTable table = new JTable(m);
        Tables.style(table);
        Tables.widths(table, 200, 120, 130, 130, 90, 170);
        table.getColumnModel().getColumn(4).setCellRenderer(new Tables.ColoredTextCell(SwingConstants.LEFT, (t, r) -> {
            Long s = affected.get(r).getShiftDays();
            return s == null ? Theme.TEXT_SECONDARY : s > 0 ? Theme.WARNING : s < 0 ? Theme.SUCCESS : Theme.TEXT_SECONDARY;
        }));
        table.getColumnModel().getColumn(5).setCellRenderer(new Tables.ColoredTextCell(SwingConstants.LEFT, (t, r) -> {
            Feasibility f = affected.get(r).getAfter();
            return f == Feasibility.ON_TRACK ? Theme.SUCCESS : f == Feasibility.DELAYED ? Theme.WARNING : Theme.DANGER;
        }));
        return card("Changes in task completion dates", affected.size() + " of " + a.getTaskImpacts().size() + " tasks finish on a different day or with a different outlook.", Tables.panel(table));
    }

    private String finish(LocalDate d) { return d == null ? "not scheduled" : Ui.shortDate(d); }

    // ----- delays and affected tasks -----
    private JComponent delaysCard(ImpactAnalysis a) {
        JPanel list = Ui.vbox();
        for (studybuddy.scheduling.TaskForecast f : a.getImpossible())
            list.add(Rows.row(Ui.wrapped(f.getMessage(), Theme.TEXT, 285), new Pill("Impossible", Theme.DANGER)));
        for (studybuddy.scheduling.TaskForecast f : a.getDelayed())
            list.add(Rows.row(Ui.wrapped(f.getMessage(), Theme.TEXT, 285), new Pill("Delayed", Theme.WARNING)));
        if (list.getComponentCount() == 0) list.add(Rows.empty("No task is expected to miss its deadline."));
        return card("Potential delays", null, list);
    }

    private JComponent affectedCard(ImpactAnalysis a) {
        Map<String, List<TaskImpact>> bySubject = new LinkedHashMap<>();
        for (TaskImpact t : a.getAffectedTasks()) bySubject.computeIfAbsent(t.getSubjectName(), k -> new ArrayList<>()).add(t);
        JPanel list = Ui.vbox();
        for (Map.Entry<String, List<TaskImpact>> e : bySubject.entrySet()) {
            StringBuilder names = new StringBuilder();
            for (TaskImpact t : e.getValue()) names.append(names.length() == 0 ? "" : ", ").append(t.getTitle());
            int n = e.getValue().size();
            list.add(Rows.row(Rows.twoLines(e.getKey(), Theme.TEXT, names.toString(), false), new Pill(n + (n == 1 ? " task" : " tasks"), Theme.ACCENT)));
        }
        if (bySubject.isEmpty()) list.add(Rows.empty("No subject is affected."));
        return card("Affected subjects and tasks", null, list);
    }

    // ----- overall analysis -----
    private JComponent impactCard(ImpactAnalysis a) {
        JPanel box = Ui.vbox();
        int riskBefore = a.getBaselineDelayedCount() + a.getBaselineImpossibleCount(), riskAfter = a.getDelayed().size() + a.getImpossible().size();
        String verdict = riskAfter > riskBefore ? "This change makes your plan riskier." : riskAfter < riskBefore ? "This change makes your plan safer." : a.getAffectedTasks().isEmpty()
                ? "This change has no real effect on your plan." : "Your deadlines stay as safe as before, but some work moves.";
        Ui.addAll(box, Ui.label(verdict, Theme.bold(14), riskAfter > riskBefore ? Theme.DANGER : Theme.SUCCESS), Ui.vgap(8),
                Ui.wrapped(String.format(Locale.ROOT, "Study time until %s changes by %+.1fh (%.1fh → %.1fh). Tasks at risk: %d → %d. Fully booked days: %d → %d. Deadline conflicts: %d → %d.",
                        Ui.shortDate(a.getWindowEnd()), a.getAvailableHoursChange(), a.getOriginalAvailableHours(), a.getSimulatedAvailableHours(), riskBefore, riskAfter,
                        a.getBaselineOverloadedDayCount(), a.getOverloadedDays().size(), a.getBaselineConflictCount(), a.getDeadlineConflicts().size()), Theme.TEXT_SECONDARY, 900));
        for (ImpactAnalysis.DeadlineConflict c : a.getDeadlineConflicts())
            Ui.addAll(box, Ui.vgap(6), Ui.label("• " + c, Theme.font(13), Theme.WARNING));
        Ui.addAll(box, Ui.vgap(16), Ui.heading("Suggested adjustments"), Ui.vgap(4));
        for (String s : a.getSuggestions()) box.add(Rows.row(Ui.wrapped(s, Theme.TEXT, 900), null));
        Ui.addAll(box, Ui.vgap(14), Ui.label(SimulationResult.DISCLAIMER, Theme.font(12), Theme.TEXT_SECONDARY), Ui.vgap(6));
        for (String note : last.getHistoryNotes()) Ui.addAll(box, Ui.label("History: " + note, Theme.font(11), Theme.TEXT_SECONDARY));
        return card("Overall impact analysis", null, box);
    }
}
