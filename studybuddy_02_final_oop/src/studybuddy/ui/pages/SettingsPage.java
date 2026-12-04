package studybuddy.ui.pages;

import studybuddy.exception.StudyBuddyException;
import studybuddy.model.PlanAdjustments;
import studybuddy.model.StudyItem;
import studybuddy.model.StudyPlanner;
import studybuddy.ui.*;
import studybuddy.ui.components.*;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Map;

/** Profile, default daily hours and management of the plan adjustments (skipped days, postponed tasks, focus subject). */
public class SettingsPage extends Page {
    private final DarkTextField nameField = new DarkTextField();
    private final DarkTextField courseField = new DarkTextField().placeholder("e.g. BS Computer Science");
    private final DarkTextField hoursField = new DarkTextField();
    private final JLabel error = Ui.errorLabel();
    private final JPanel adjustments = Ui.vbox();
    private final DarkButton clearAll = new DarkButton("Clear all adjustments", DarkButton.Style.DANGER, Icons.Kind.TRASH);

    public SettingsPage(AppContext ctx) {
        super(ctx);
        error.setVisible(false);
        DarkButton save = new DarkButton("Save changes", DarkButton.Style.PRIMARY, Icons.Kind.SAVE);
        save.addActionListener(e -> save());
        clearAll.addActionListener(e -> clearAll());

        Card profile = new Card(22);
        JPanel box = Ui.vbox();
        JPanel row = new JPanel(new GridLayout(1, 2, 14, 0));
        row.setOpaque(false);
        row.add(Ui.field("Student name", nameField));
        row.add(Ui.field("Course", courseField));
        JPanel hours = Ui.vbox();
        Ui.addAll(hours, Ui.field("Default daily study hours", hoursField), Ui.vgap(4),
                Ui.muted("Used by the schedule and the What-If simulator. Between 0 and 24."));
        JPanel left = Ui.transparent(new BorderLayout());
        left.add(hours, BorderLayout.WEST);
        Ui.addAll(box, Ui.heading("Profile and study habits"), Ui.vgap(16), row, Ui.vgap(16), left, Ui.vgap(10), error, Ui.vgap(6), save);
        profile.add(box, BorderLayout.NORTH);
        profile.setAlignmentX(Component.LEFT_ALIGNMENT);

        Card plan = new Card(22);
        JPanel planBox = Ui.vbox();
        JPanel head = Ui.transparent(new BorderLayout());
        head.add(Ui.heading("Study plan adjustments"), BorderLayout.WEST);
        head.add(clearAll, BorderLayout.EAST);
        head.setAlignmentX(Component.LEFT_ALIGNMENT);
        adjustments.setAlignmentX(Component.LEFT_ALIGNMENT);
        Ui.addAll(planBox, head, Ui.vgap(4), Ui.muted("Changes you applied from the What-If Simulator. They are used whenever a schedule is generated."), Ui.vgap(8));
        planBox.add(adjustments);
        plan.add(planBox, BorderLayout.NORTH);
        plan.setAlignmentX(Component.LEFT_ALIGNMENT);

        Card data = new Card(22);
        JPanel dataBox = Ui.vbox();
        Ui.addAll(dataBox, Ui.heading("Your data"), Ui.vgap(8),
                Ui.muted("Saved automatically in: " + ctx.files().getDirectory().toAbsolutePath()),
                Ui.vgap(4), Ui.muted("Reports and CSV files are written to: " + ctx.exportDirectory().toAbsolutePath()));
        data.add(dataBox, BorderLayout.NORTH);
        data.setAlignmentX(Component.LEFT_ALIGNMENT);

        Ui.addAll(body, header("Settings", "Your profile, study hours and plan adjustments."), profile, Ui.vgap(16), plan, Ui.vgap(16), data);
    }

    @Override public String title() { return "Settings"; }

    // ----- test hooks -----
    public DarkTextField nameField() { return nameField; }
    public DarkTextField courseField() { return courseField; }
    public DarkTextField hoursField() { return hoursField; }
    public String errorText() { return error.getText().trim(); }
    public JPanel adjustmentRows() { return adjustments; }

    @Override public void refresh() {
        nameField.setText(ctx.student().getName());
        courseField.setText(ctx.student().getCourse());
        hoursField.setText(trim(ctx.planner().getDailyAvailableHours()));
        Ui.setError(error, null);
        rebuildAdjustments();
    }

    private static String trim(double v) { return v == Math.rint(v) ? String.valueOf((long) v) : String.format(Locale.ROOT, "%.1f", v); }

    /** Saves name, course and daily hours. If any value is invalid nothing is changed. */
    public void save() {
        String oldName = ctx.student().getName(), oldCourse = ctx.student().getCourse();
        double oldHours = ctx.planner().getDailyAvailableHours();
        try {
            double hours = Fields.parseNumber(hoursField.getText(), "Default daily study hours");
            ctx.student().setName(nameField.getText());
            ctx.student().setCourse(courseField.getText());
            ctx.planner().setDailyAvailableHours(hours);
            Ui.setError(error, null);
            ctx.dataChanged();
            ctx.toast("Settings saved");
        } catch (StudyBuddyException e) {
            try { ctx.student().setName(oldName); ctx.planner().setDailyAvailableHours(oldHours); } catch (StudyBuddyException ignored) { }
            ctx.student().setCourse(oldCourse);
            Ui.setError(error, e.getMessage());
        }
    }

    private void rebuildAdjustments() {
        adjustments.removeAll();
        PlanAdjustments adj = ctx.planner().getAdjustments();
        StudyPlanner planner = ctx.planner();
        for (Map.Entry<LocalDate, Double> e : adj.getHourOverrides().entrySet()) {
            LocalDate date = e.getKey();
            String sub = e.getValue() == 0 ? "No study time (day skipped)" : Ui.hours(e.getValue()) + " available (default " + Ui.hours(planner.getDailyAvailableHours()) + ")";
            adjustments.add(adjustmentRow("Study hours on " + Ui.shortDate(date), sub, () -> adj.clearHoursForDate(date)));
        }
        for (Map.Entry<Integer, LocalDate> e : adj.getPostponements().entrySet()) {
            int id = e.getKey();
            String name = "Task #" + id;
            try { StudyItem t = planner.findTask(id); name = t.getTitle(); } catch (StudyBuddyException ignored) { }
            adjustments.add(adjustmentRow("Postponed: " + name, "Will not be scheduled before " + Ui.shortDate(e.getValue()), () -> adj.clearPostponement(id)));
        }
        if (adj.getFocusSubjectId() != null) {
            String name = "Subject #" + adj.getFocusSubjectId();
            try { name = planner.findSubject(adj.getFocusSubjectId()).getName(); } catch (StudyBuddyException ignored) { }
            adjustments.add(adjustmentRow("Focus on " + name, String.format(Locale.ROOT, "%.0f%% of every day's study time", adj.getFocusSharePercent()), adj::clearFocus));
        }
        boolean empty = adj.isEmpty();
        if (empty) adjustments.add(Rows.empty("No adjustments. Your plan uses your default daily hours."));
        clearAll.setVisible(!empty);
        adjustments.revalidate();
        adjustments.repaint();
    }

    private JPanel adjustmentRow(String title, String sub, Runnable remove) {
        DarkButton b = new DarkButton("Remove", DarkButton.Style.SECONDARY, Icons.Kind.CLOSE);
        b.addActionListener(e -> { remove.run(); ctx.dataChanged(); ctx.toast("Adjustment removed"); });
        return Rows.row(Rows.twoLines(title, Theme.TEXT, sub, false), b);
    }

    private void clearAll() {
        if (!ctx.ui().confirm("Clear all adjustments", "Your plan goes back to the normal daily hours, with no skipped days, postponed tasks or focus subject.", "Clear adjustments", true)) return;
        ctx.planner().getAdjustments().clear();
        ctx.dataChanged();
        ctx.toast("Adjustments cleared");
    }
}
