package studybuddy.ui.pages;

import studybuddy.exception.StudyBuddyException;
import studybuddy.model.*;
import studybuddy.ui.*;
import studybuddy.ui.components.*;
import studybuddy.ui.forms.TaskForm;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.*;
import java.util.List;

/** All tasks with search, filters (subject, type, priority, status), sorting and the add/edit/complete/delete actions. */
public class TasksPage extends Page {
    private final TaskModel model = new TaskModel();
    private final JTable table = new JTable(model);
    private final DarkTextField search = new DarkTextField().placeholder("Search tasks...");
    private final DarkComboBox<Option<Subject>> subjectBox = new DarkComboBox<>();
    private final DarkComboBox<Option<TaskType>> typeBox = new DarkComboBox<>();
    private final DarkComboBox<Option<Priority>> priorityBox = new DarkComboBox<>();
    private final DarkComboBox<Option<TaskStatus>> statusBox = new DarkComboBox<>();
    private final DarkComboBox<Option<Boolean>> sortBox = new DarkComboBox<>();
    private final DarkButton editButton = new DarkButton("Edit", DarkButton.Style.SECONDARY, Icons.Kind.EDIT);
    private final DarkButton completeButton = new DarkButton("Mark completed", DarkButton.Style.SECONDARY, Icons.Kind.CHECK);
    private final DarkButton deleteButton = new DarkButton("Delete", DarkButton.Style.DANGER, Icons.Kind.TRASH);
    private final JLabel count = Ui.muted("");
    private final JPanel emptyNote = Ui.transparent(new BorderLayout());
    private boolean updating;
    private Integer selectedId;

    public TasksPage(AppContext ctx) {
        super(ctx);
        Tables.style(table);
        Tables.widths(table, 230, 130, 100, 100, 130, 70, 70, 110);
        Tables.align(table, 5, SwingConstants.RIGHT);
        Tables.align(table, 6, SwingConstants.RIGHT);
        Tables.pill(table, 3, v -> Theme.priorityColor((Priority) v), true);
        Tables.pill(table, 7, v -> Theme.statusColor((TaskStatus) v), false);
        table.getColumnModel().getColumn(2).setCellRenderer(new Tables.ColoredTextCell(SwingConstants.LEFT, (t, r) -> Theme.TEXT_SECONDARY));
        table.getColumnModel().getColumn(4).setCellRenderer(new Tables.ColoredTextCell(SwingConstants.LEFT, (t, r) -> {
            StudyItem item = model.itemAt(r);
            if (item == null || !item.isUnfinished()) return Theme.TEXT_SECONDARY;
            long days = item.getDaysLeft(ctx.today());
            return days < 0 ? Theme.DANGER : days <= StudyPlanner.DEFAULT_ALERT_DAYS ? Theme.WARNING : Theme.TEXT;
        }));
        table.getSelectionModel().addListSelectionListener(e -> {
            if (updating || e.getValueIsAdjusting()) return;
            StudyItem t = model.itemAt(table.getSelectedRow());
            selectedId = t == null ? null : t.getId();
            updateButtons();
        });
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { if (e.getClickCount() == 2 && selectedTask() != null) edit(); }
        });

        typeBox.addItem(new Option<>(null, "All types"));
        for (TaskType t : TaskType.values()) typeBox.addItem(new Option<>(t, t.getLabel()));
        priorityBox.addItem(new Option<>(null, "All priorities"));
        for (Priority p : Priority.values()) priorityBox.addItem(new Option<>(p, p.getLabel()));
        statusBox.addItem(new Option<>(null, "All statuses"));
        for (TaskStatus s : TaskStatus.values()) statusBox.addItem(new Option<>(s, s.getLabel()));
        sortBox.addItem(new Option<>(true, "Sort by priority"));
        sortBox.addItem(new Option<>(false, "Sort by deadline"));
        subjectBox.addItem(new Option<>(null, "All subjects"));
        for (JComboBox<?> b : List.of(subjectBox, typeBox, priorityBox, statusBox, sortBox)) b.addActionListener(e -> { if (!updating) reload(); });
        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { if (!updating) reload(); }
            @Override public void removeUpdate(DocumentEvent e) { if (!updating) reload(); }
            @Override public void changedUpdate(DocumentEvent e) { if (!updating) reload(); }
        });
        editButton.addActionListener(e -> edit());
        completeButton.addActionListener(e -> complete());
        deleteButton.addActionListener(e -> delete());

        DarkButton add = new DarkButton("Add task", DarkButton.Style.PRIMARY, Icons.Kind.PLUS);
        add.addActionListener(e -> TaskForm.show(ctx, null, subjectBox.getSelectedItem() == null || subjectBox.getItemAt(subjectBox.getSelectedIndex()).value() == null
                ? null : subjectBox.getItemAt(subjectBox.getSelectedIndex()).value().getId()));

        JPanel searchRow = Ui.transparent(new BorderLayout(12, 0));
        searchRow.add(search, BorderLayout.CENTER);
        searchRow.add(add, BorderLayout.EAST);
        JPanel filters = new JPanel(new GridLayout(1, 5, 10, 0));
        filters.setOpaque(false);
        for (JComponent c : List.of(subjectBox, typeBox, priorityBox, statusBox, sortBox)) filters.add(c);
        JPanel actions = Ui.transparent(new FlowLayout(FlowLayout.LEFT, 0, 0));
        actions.add(editButton);
        actions.add(Ui.hgap(8));
        actions.add(completeButton);
        actions.add(Ui.hgap(8));
        actions.add(deleteButton);
        JPanel actionRow = Ui.transparent(new BorderLayout());
        actionRow.add(actions, BorderLayout.WEST);
        actionRow.add(count, BorderLayout.EAST);

        Card card = new Card(20);
        JPanel north = Ui.vbox();
        Ui.addAll(north, searchRow, Ui.vgap(10), filters, Ui.vgap(14), actionRow, Ui.vgap(10));
        emptyNote.add(Rows.empty("No tasks match your filters."), BorderLayout.NORTH);
        JPanel centre = Ui.transparent(new BorderLayout());
        centre.add(Tables.panel(table), BorderLayout.NORTH);
        centre.add(emptyNote, BorderLayout.CENTER);
        card.add(north, BorderLayout.NORTH);
        card.add(centre, BorderLayout.CENTER);
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        Ui.addAll(body, header("Tasks", "Assignments, quizzes, exams and readings, ranked by priority."), card);
    }

    @Override public String title() { return "Tasks"; }

    // ----- test hooks -----
    public JTable table() { return table; }
    public DarkTextField searchField() { return search; }
    public DarkComboBox<Option<Subject>> subjectBox() { return subjectBox; }
    public DarkComboBox<Option<TaskType>> typeBox() { return typeBox; }
    public DarkComboBox<Option<Priority>> priorityBox() { return priorityBox; }
    public DarkComboBox<Option<TaskStatus>> statusBox() { return statusBox; }
    public DarkComboBox<Option<Boolean>> sortBox() { return sortBox; }
    public DarkButton editButton() { return editButton; }
    public DarkButton completeButton() { return completeButton; }
    public DarkButton deleteButton() { return deleteButton; }
    public List<StudyItem> visible() { return model.items; }
    public StudyItem selectedTask() { return model.itemAt(table.getSelectedRow()); }
    public String countText() { return count.getText(); }

    public void selectTask(int taskId) {
        for (int i = 0; i < model.items.size(); i++) if (model.items.get(i).getId() == taskId) { table.setRowSelectionInterval(i, i); return; }
    }

    @Override public void refresh() {
        updating = true;
        Integer keep = null;
        Option<Subject> current = subjectBox.getSelectedItem() == null ? null : subjectBox.getItemAt(subjectBox.getSelectedIndex());
        if (current != null && current.value() != null) keep = current.value().getId();
        subjectBox.removeAllItems();
        subjectBox.addItem(new Option<>(null, "All subjects"));
        for (Subject s : ctx.planner().getAllSubjects()) {
            subjectBox.addItem(new Option<>(s, s.getName()));
            if (keep != null && s.getId() == keep) subjectBox.setSelectedIndex(subjectBox.getItemCount() - 1);
        }
        updating = false;
        reload();
    }

    /** Applies sorting (backend order), search (backend search) and the filters. */
    private void reload() {
        StudyPlanner planner = ctx.planner();
        List<StudyItem> base = sortBox.getItemAt(sortBox.getSelectedIndex()).value() ? planner.getTasksByPriority(ctx.today()) : planner.getTasksByDeadline();
        Set<Integer> matches = null;
        String keyword = search.getText().trim();
        if (!keyword.isEmpty()) {
            matches = new HashSet<>();
            try { for (StudyItem t : planner.searchTasks(keyword)) matches.add(t.getId()); } catch (StudyBuddyException ignored) { }
        }
        Subject subject = subjectBox.getItemAt(subjectBox.getSelectedIndex()).value();
        TaskType type = typeBox.getItemAt(typeBox.getSelectedIndex()).value();
        Priority priority = priorityBox.getItemAt(priorityBox.getSelectedIndex()).value();
        TaskStatus status = statusBox.getItemAt(statusBox.getSelectedIndex()).value();
        List<StudyItem> result = new ArrayList<>();
        for (StudyItem t : base) {
            if (matches != null && !matches.contains(t.getId())) continue;
            if (subject != null && t.getSubject().getId() != subject.getId()) continue;
            if (type != null && t.getTaskType() != type) continue;
            if (priority != null && t.getPriorityLevel() != priority) continue;
            if (status != null && t.getStatus() != status) continue;
            result.add(t);
        }
        updating = true;
        model.setItems(result);
        int row = -1;
        for (int i = 0; i < result.size(); i++) if (selectedId != null && result.get(i).getId() == selectedId) row = i;
        if (row >= 0) table.setRowSelectionInterval(row, row); else { table.clearSelection(); selectedId = null; }
        updating = false;
        count.setText("Showing " + result.size() + " of " + planner.getAllTasks().size() + " tasks");
        emptyNote.setVisible(result.isEmpty());
        updateButtons();
        revalidate();
        repaint();
    }

    private void updateButtons() {
        StudyItem t = selectedTask();
        editButton.setEnabled(t != null);
        deleteButton.setEnabled(t != null);
        completeButton.setEnabled(t != null && t.isUnfinished());
    }

    private void edit() {
        StudyItem t = selectedTask();
        if (t != null) TaskForm.show(ctx, t, null);
    }

    private void complete() {
        StudyItem t = selectedTask();
        if (t == null || !t.isUnfinished()) return;
        if (ctx.perform(() -> ctx.planner().markTaskCompleted(t.getId()))) {
            ctx.dataChanged();
            ctx.toast("Marked as completed");
        }
    }

    private void delete() {
        StudyItem t = selectedTask();
        if (t == null) return;
        if (!ctx.ui().confirm("Delete task", "Delete \"" + t.getTitle() + "\" and the study sessions logged for it? This cannot be undone.", "Delete task", true)) return;
        if (ctx.perform(() -> ctx.planner().deleteTask(t.getId()))) {
            selectedId = null;
            ctx.dataChanged();
            ctx.toast("Task deleted");
        }
    }

    // ------------------------------------------------------------------ table model
    private static class TaskModel extends AbstractTableModel {
        private static final String[] COLUMNS = {"Task", "Subject", "Type", "Priority", "Deadline", "Est.", "Left", "Status"};
        private List<StudyItem> items = new ArrayList<>();

        void setItems(List<StudyItem> items) {
            this.items = items;
            fireTableDataChanged();
        }

        StudyItem itemAt(int row) { return row >= 0 && row < items.size() ? items.get(row) : null; }

        @Override public int getRowCount() { return items.size(); }
        @Override public int getColumnCount() { return COLUMNS.length; }
        @Override public String getColumnName(int c) { return COLUMNS[c]; }

        @Override public Object getValueAt(int r, int c) {
            StudyItem t = items.get(r);
            switch (c) {
                case 0: return t.getTitle();
                case 1: return t.getSubjectName();
                case 2: return t.getTaskType().getLabel();
                case 3: return t.getPriorityLevel();
                case 4: return Ui.shortDate(t.getDeadline());
                case 5: return Ui.hours(t.getEstimatedHours());
                case 6: return Ui.hours(t.getRemainingHours());
                default: return t.getStatus();
            }
        }
    }
}
