package studybuddy.ui.pages;

import studybuddy.exception.InvalidInputException;
import studybuddy.exception.StudyBuddyException;
import studybuddy.model.*;
import studybuddy.ui.*;
import studybuddy.ui.components.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Log a study session (left) and browse the history with filters (right). */
public class SessionsPage extends Page {
    private final DarkComboBox<Option<StudyItem>> taskBox = new DarkComboBox<>();
    private final DateField dateField = new DateField("Date", LocalDate.now());
    private final DarkTextField hoursField = new DarkTextField().placeholder("e.g. 1.5");
    private final DarkTextArea notesArea = new DarkTextArea(3).placeholder("Optional: what did you cover?");
    private final JLabel error = Ui.errorLabel();
    { error.setVisible(false); }
    private final DarkComboBox<Option<Subject>> subjectFilter = new DarkComboBox<>();
    private final DateField dateFilter = new DateField("Date");
    private final DefaultTableModel model = Tables.readOnly("Date", "Subject", "Task", "Hours", "Notes");
    private final JTable table = new JTable(model);
    private final JLabel total = Ui.label("0.0h", Theme.bold(24), Theme.TEXT);
    private final JLabel totalNote = Ui.muted("");
    private final JPanel emptyNote = Ui.transparent(new BorderLayout());
    private boolean updating;

    public SessionsPage(AppContext ctx) {
        super(ctx);
        Tables.style(table);
        Tables.widths(table, 76, 105, 140, 76, 120);
        Tables.align(table, 3, SwingConstants.RIGHT);
        table.getColumnModel().getColumn(4).setCellRenderer(new Tables.ColoredTextCell(SwingConstants.LEFT, (t, r) -> Theme.TEXT_SECONDARY));
        dateFilter.placeholder("Any date");
        taskBox.setPreferredSize(new Dimension(140, 38));      // long task names must not widen the form card
        subjectFilter.addActionListener(e -> { if (!updating) reload(); });
        dateFilter.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { if (!updating) reload(); }
            @Override public void removeUpdate(DocumentEvent e) { if (!updating) reload(); }
            @Override public void changedUpdate(DocumentEvent e) { if (!updating) reload(); }
        });

        // ----- log form -----
        DarkButton log = new DarkButton("Log session", DarkButton.Style.PRIMARY, Icons.Kind.PLUS);
        log.addActionListener(e -> logSession());
        Card form = new Card(22);
        JPanel box = Ui.vbox();
        JPanel row = new JPanel(new GridLayout(1, 2, 12, 0));
        row.setOpaque(false);
        row.add(Ui.field("Date", dateField));
        row.add(Ui.field("Hours studied", hoursField));
        Ui.addAll(box, Ui.heading("Log a study session"), Ui.vgap(4), Ui.muted("Studying reduces the remaining hours of the task."), Ui.vgap(18),
                Ui.field("Task", taskBox), Ui.vgap(14), row, Ui.vgap(14), Ui.field("Notes", notesArea), Ui.vgap(8), error, Ui.vgap(6), log);
        form.add(box, BorderLayout.NORTH);

        // ----- history -----
        Card history = new Card(22);
        JPanel hbox = Ui.vbox();
        JPanel totals = Ui.transparent(new BorderLayout());
        JPanel totalText = Ui.vbox();
        Ui.addAll(totalText, Ui.muted("Total study hours"), Ui.vgap(2), total, totalNote);
        totals.add(totalText, BorderLayout.WEST);
        subjectFilter.setPreferredSize(new Dimension(160, 38));
        dateFilter.setPreferredSize(new Dimension(130, 38));
        JPanel filters = Ui.transparent(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        filters.add(subjectFilter);
        filters.add(dateFilter);
        totals.add(filters, BorderLayout.EAST);
        totals.setAlignmentX(Component.LEFT_ALIGNMENT);
        emptyNote.add(Rows.empty("No study sessions match."), BorderLayout.NORTH);
        JPanel tablePart = Ui.transparent(new BorderLayout());
        tablePart.add(Tables.panel(table), BorderLayout.NORTH);
        tablePart.add(emptyNote, BorderLayout.CENTER);
        tablePart.setAlignmentX(Component.LEFT_ALIGNMENT);
        Ui.addAll(hbox, totals, Ui.vgap(16), Ui.heading("Session history"), Ui.vgap(6), tablePart);
        history.add(hbox, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.anchor = GridBagConstraints.NORTH;
        c.weighty = 1;
        c.weightx = 0.34; c.gridx = 0; c.insets = new Insets(0, 0, 0, 8); grid.add(form, c);
        c.weightx = 0.66; c.gridx = 1; c.insets = new Insets(0, 8, 0, 0); grid.add(history, c);
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);
        Ui.addAll(body, header("Study Sessions", "Record what you actually studied and watch your hours add up."), grid);
    }

    @Override public String title() { return "Study Sessions"; }

    // ----- test hooks -----
    public DarkComboBox<Option<StudyItem>> taskBox() { return taskBox; }
    public DateField dateField() { return dateField; }
    public DarkTextField hoursField() { return hoursField; }
    public DarkTextArea notesArea() { return notesArea; }
    public DarkComboBox<Option<Subject>> subjectFilter() { return subjectFilter; }
    public DateField dateFilter() { return dateFilter; }
    public JTable table() { return table; }
    public String errorText() { return error.getText().trim(); }
    public String totalText() { return total.getText(); }

    @Override public void refresh() {
        updating = true;
        Integer keepTask = taskBox.getSelectedItem() == null ? null : taskBox.getItemAt(taskBox.getSelectedIndex()).value().getId();
        taskBox.removeAllItems();
        for (StudyItem t : ctx.planner().getUnfinishedTasks()) {
            taskBox.addItem(new Option<>(t, t.getTitle() + "  ·  " + t.getSubjectName() + "  (" + Ui.hours(t.getRemainingHours()) + " left)"));
            if (keepTask != null && t.getId() == keepTask) taskBox.setSelectedIndex(taskBox.getItemCount() - 1);
        }
        Integer keepSubject = null;
        if (subjectFilter.getSelectedItem() != null && subjectFilter.getItemAt(subjectFilter.getSelectedIndex()).value() != null)
            keepSubject = subjectFilter.getItemAt(subjectFilter.getSelectedIndex()).value().getId();
        subjectFilter.removeAllItems();
        subjectFilter.addItem(new Option<>(null, "All subjects"));
        for (Subject s : ctx.planner().getAllSubjects()) {
            subjectFilter.addItem(new Option<>(s, s.getName()));
            if (keepSubject != null && s.getId() == keepSubject) subjectFilter.setSelectedIndex(subjectFilter.getItemCount() - 1);
        }
        updating = false;
        reload();
    }

    /** Validates the form and logs the session through the planner (which also reduces the task's remaining hours). */
    public void logSession() {
        try {
            if (taskBox.getItemCount() == 0) throw new InvalidInputException("There is no unfinished task to log a session for.");
            StudyItem task = taskBox.getItemAt(taskBox.getSelectedIndex()).value();
            LocalDate date = dateField.getDate();
            double hours = Fields.parseNumber(hoursField.getText(), "Hours studied");
            ctx.planner().logSession(task.getId(), date, hours, notesArea.getText());
            Ui.setError(error, null);
            hoursField.setText("");
            notesArea.setText("");
            ctx.dataChanged();
            ctx.toast("Logged " + Ui.hours(hours) + " for " + task.getTitle());
        } catch (StudyBuddyException e) {
            Ui.setError(error, e.getMessage());
        }
    }

    private void reload() {
        StudyPlanner planner = ctx.planner();
        List<StudySession> list = new ArrayList<>(planner.getSessions());
        Subject subject = subjectFilter.getSelectedItem() == null ? null : subjectFilter.getItemAt(subjectFilter.getSelectedIndex()).value();
        try {
            if (subject != null) list = planner.getSessionsBySubject(subject.getId());
        } catch (StudyBuddyException ignored) { }
        if (!dateFilter.getText().trim().isEmpty()) {
            try {
                LocalDate d = dateFilter.getDate();
                List<StudySession> onDay = planner.getSessionsByDate(d);
                list.retainAll(onDay);
            } catch (InvalidInputException ignored) { /* typing in progress: no date filter yet */ }
        }
        list.sort(Comparator.comparing(StudySession::getDate).thenComparingInt(StudySession::getId).reversed());
        model.setRowCount(0);
        double shownHours = 0;
        for (StudySession s : list) {
            shownHours += s.getHours();
            model.addRow(new Object[]{Ui.compactDate(s.getDate()), s.getSubjectName(), s.getTask().getTitle(), Ui.hours(s.getHours()), s.getNotes()});
        }
        total.setText(Ui.hours(planner.getTotalStudyHours()));
        totalNote.setText(list.size() == planner.getSessions().size()
                ? planner.getSessions().size() + " sessions"
                : String.format(Locale.ROOT, "Showing %d of %d sessions (%.1fh)", list.size(), planner.getSessions().size(), shownHours));
        emptyNote.setVisible(list.isEmpty());
        body.revalidate();
        body.repaint();
    }
}
