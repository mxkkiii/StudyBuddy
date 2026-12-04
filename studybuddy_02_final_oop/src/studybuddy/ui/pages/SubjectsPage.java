package studybuddy.ui.pages;

import studybuddy.exception.StudyBuddyException;
import studybuddy.model.*;
import studybuddy.ui.*;
import studybuddy.ui.components.*;
import studybuddy.ui.forms.SubjectForm;
import studybuddy.ui.forms.TaskForm;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Subject list (with search) on the left, details and tasks of the selected subject on the right. */
public class SubjectsPage extends Page {
    private final DarkTextField search = new DarkTextField().placeholder("Search subjects...");
    private final DefaultTableModel model = Tables.readOnly("Subject", "Tasks", "Left", "Studied");
    private final JTable table = new JTable(model);
    private final JLabel count = Ui.muted("");
    private final JPanel emptyNote = Ui.transparent(new BorderLayout());
    private final Card detail = new Card(22);
    private List<Subject> shown = new ArrayList<>();
    private Integer selectedId;
    private boolean updating;

    public SubjectsPage(AppContext ctx) {
        super(ctx);
        Tables.style(table);
        Tables.widths(table, 150, 70, 80, 90);
        Tables.align(table, 1, SwingConstants.RIGHT);
        Tables.align(table, 2, SwingConstants.RIGHT);
        Tables.align(table, 3, SwingConstants.RIGHT);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (updating || e.getValueIsAdjusting()) return;
            int row = table.getSelectedRow();
            selectedId = row >= 0 && row < shown.size() ? shown.get(row).getId() : null;
            showDetail(subjectById(selectedId));
        });
        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { refresh(); }
            @Override public void removeUpdate(DocumentEvent e) { refresh(); }
            @Override public void changedUpdate(DocumentEvent e) { refresh(); }
        });

        DarkButton add = new DarkButton("Add subject", DarkButton.Style.PRIMARY, Icons.Kind.PLUS);
        add.addActionListener(e -> SubjectForm.show(ctx, null));
        Card list = new Card(20);
        JPanel top = Ui.transparent(new BorderLayout(12, 0));
        top.setBorder(new EmptyBorder(0, 0, 14, 0));
        top.add(search, BorderLayout.CENTER);
        top.add(add, BorderLayout.EAST);
        JPanel head = Ui.transparent(new BorderLayout());
        head.add(Ui.heading("All subjects"), BorderLayout.WEST);
        head.add(count, BorderLayout.EAST);
        head.setBorder(new EmptyBorder(0, 0, 12, 0));
        JPanel north = Ui.vbox();
        Ui.addAll(north, head, top);
        emptyNote.add(Rows.empty("No subjects match."), BorderLayout.NORTH);
        JPanel centre = Ui.transparent(new BorderLayout());
        centre.add(Tables.panel(table), BorderLayout.NORTH);
        centre.add(emptyNote, BorderLayout.CENTER);
        list.add(north, BorderLayout.NORTH);
        list.add(centre, BorderLayout.CENTER);

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.anchor = GridBagConstraints.NORTH;
        c.weighty = 1;
        c.weightx = 0.52; c.gridx = 0; c.insets = new Insets(0, 0, 0, 8); grid.add(list, c);
        c.weightx = 0.48; c.gridx = 1; c.insets = new Insets(0, 8, 0, 0); grid.add(detail, c);
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);
        Ui.addAll(body, header("Subjects", "Everything you are studying, in one place."), grid);
    }

    @Override public String title() { return "Subjects"; }

    private Subject subjectById(Integer id) {
        if (id == null) return null;
        for (Subject s : shown) if (s.getId() == id) return s;
        return null;
    }

    public JTable table() { return table; }
    public DarkTextField searchField() { return search; }
    public int selectedSubjectId() { return selectedId == null ? -1 : selectedId; }

    @Override public void refresh() {
        updating = true;
        String keyword = search.getText().trim();
        try {
            shown = keyword.isEmpty() ? ctx.planner().getAllSubjects() : ctx.planner().searchSubjects(keyword);
        } catch (StudyBuddyException e) {
            shown = new ArrayList<>();
        }
        model.setRowCount(0);
        int selectRow = -1;
        for (int i = 0; i < shown.size(); i++) {
            Subject s = shown.get(i);
            model.addRow(new Object[]{s.getName(), s.getTasks().size(), Ui.hours(s.getTotalRemainingHours()), Ui.hours(studied(s))});
            if (selectedId != null && s.getId() == selectedId) selectRow = i;
        }
        if (selectRow < 0 && !shown.isEmpty()) { selectRow = 0; selectedId = shown.get(0).getId(); }
        if (shown.isEmpty()) selectedId = null;
        if (selectRow >= 0) table.setRowSelectionInterval(selectRow, selectRow); else table.clearSelection();
        count.setText(shown.size() + (shown.size() == 1 ? " subject" : " subjects"));
        emptyNote.setVisible(shown.isEmpty());
        updating = false;
        showDetail(subjectById(selectedId));
        revalidate();
        repaint();
    }

    private double studied(Subject s) {
        Double h = ctx.planner().getStudyHoursPerSubject().get(s.getName());
        return h == null ? 0 : h;
    }

    // ------------------------------------------------------------------ detail panel
    private void showDetail(Subject s) {
        detail.removeAll();
        if (s == null) {
            JLabel l = Ui.muted("Select a subject to see its details and tasks.");
            l.setHorizontalAlignment(SwingConstants.CENTER);
            l.setBorder(new EmptyBorder(60, 0, 60, 0));
            detail.add(l, BorderLayout.CENTER);
        } else {
            JPanel box = Ui.vbox();
            int done = 0;
            for (StudyItem t : s.getTasks()) if (!t.isUnfinished()) done++;
            JPanel stats = new JPanel(new GridLayout(1, 4, 10, 0));
            stats.setOpaque(false);
            stats.add(mini(String.valueOf(s.getTasks().size()), "Tasks"));
            stats.add(mini(String.valueOf(done), "Completed"));
            stats.add(mini(Ui.hours(s.getTotalRemainingHours()), "Remaining"));
            stats.add(mini(Ui.hours(studied(s)), "Studied"));

            JPanel actions = Ui.transparent(new FlowLayout(FlowLayout.LEFT, 0, 0));
            DarkButton addTask = new DarkButton("Add task", DarkButton.Style.SECONDARY, Icons.Kind.PLUS);
            DarkButton edit = new DarkButton("Edit", DarkButton.Style.SECONDARY, Icons.Kind.EDIT);
            DarkButton delete = new DarkButton("Delete", DarkButton.Style.DANGER, Icons.Kind.TRASH);
            addTask.addActionListener(e -> TaskForm.show(ctx, null, s.getId()));
            edit.addActionListener(e -> SubjectForm.show(ctx, s));
            delete.addActionListener(e -> deleteSubject(s));
            actions.add(addTask);
            actions.add(Ui.hgap(8));
            actions.add(edit);
            actions.add(Ui.hgap(8));
            actions.add(delete);

            Ui.addAll(box, Ui.label(s.getName(), Theme.bold(20), Theme.TEXT), Ui.vgap(4),
                    Ui.muted(s.getDescription().isEmpty() ? "No description" : s.getDescription()), Ui.vgap(18), stats, Ui.vgap(16),
                    actions, Ui.vgap(22), Ui.heading("Tasks in " + s.getName()), Ui.vgap(8));
            box.add(taskTable(s));
            detail.add(box, BorderLayout.NORTH);
        }
        detail.revalidate();
        detail.repaint();
    }

    private JComponent mini(String value, String caption) {
        JPanel p = Ui.vbox();
        Ui.addAll(p, Ui.label(value, Theme.bold(18), Theme.TEXT), Ui.muted(caption));
        JPanel wrap = new Card(Theme.SECONDARY_BG, 12);
        wrap.add(p, BorderLayout.CENTER);
        return wrap;
    }

    private JComponent taskTable(Subject s) {
        if (s.getTasks().isEmpty()) {
            JComponent empty = Rows.empty("No tasks yet. Use Add task to create one.");
            return empty;
        }
        DefaultTableModel m = Tables.readOnly("Task", "Type", "Priority", "Due", "Status");
        List<StudyItem> tasks = new ArrayList<>(s.getTasks());
        tasks.sort(java.util.Comparator.comparing(StudyItem::getDeadline));
        for (StudyItem t : tasks)
            m.addRow(new Object[]{t.getTitle(), t.getTaskType().getLabel(), t.getPriorityLevel(), Ui.shortDate(t.getDeadline()), t.getStatus()});
        JTable t = new JTable(m);
        Tables.style(t);
        t.setRowHeight(42);
        Tables.widths(t, 150, 90, 90, 100, 100);
        Tables.pill(t, 2, v -> Theme.priorityColor((Priority) v), true);
        Tables.pill(t, 4, v -> Theme.statusColor((TaskStatus) v), false);
        JComponent panel = Tables.panel(t);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        return panel;
    }

    private void deleteSubject(Subject s) {
        int sessions = 0;
        try { sessions = ctx.planner().getSessionsBySubject(s.getId()).size(); } catch (StudyBuddyException ignored) { }
        String msg = String.format(Locale.ROOT, "Delete \"%s\"? This also deletes its %d task%s and %d study session%s. This cannot be undone.",
                s.getName(), s.getTasks().size(), s.getTasks().size() == 1 ? "" : "s", sessions, sessions == 1 ? "" : "s");
        if (!ctx.ui().confirm("Delete subject", msg, "Delete subject", true)) return;
        if (ctx.perform(() -> ctx.planner().deleteSubject(s.getId()))) {
            selectedId = null;
            ctx.dataChanged();
            ctx.toast("Subject deleted");
        }
    }
}
