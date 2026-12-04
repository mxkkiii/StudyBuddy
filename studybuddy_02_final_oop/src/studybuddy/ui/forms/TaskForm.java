package studybuddy.ui.forms;

import studybuddy.exception.InvalidInputException;
import studybuddy.exception.StudyBuddyException;
import studybuddy.model.*;
import studybuddy.ui.*;
import studybuddy.ui.components.*;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Add or edit a task (Assignment, Quiz, Exam or Reading task). All saving goes through StudyPlanner. */
public class TaskForm extends FormPanel {
    private final AppContext ctx;
    private final StudyItem existing;

    private final DarkComboBox<Option<Subject>> subject = new DarkComboBox<>();
    private final DarkComboBox<Option<TaskType>> type = new DarkComboBox<>();
    private final DarkTextField title = new DarkTextField().placeholder("What do you need to do?");
    private final DateField deadline = new DateField("Deadline");
    private final DarkTextField hours = new DarkTextField("2").placeholder("e.g. 2.5");
    private final DarkComboBox<Option<Integer>> difficulty = new DarkComboBox<>();
    private final DarkComboBox<Option<TaskStatus>> status = new DarkComboBox<>();
    private final DarkTextField topics = new DarkTextField().placeholder("Limits, Derivatives, ...");
    private final DarkTextField format = new DarkTextField().placeholder("e.g. PDF, ZIP, online portal");
    private final DarkTextField coverage = new DarkTextField().placeholder("e.g. Chapters 3-4");
    private final DarkTextField pages = new DarkTextField().placeholder("e.g. 40");
    private final CardLayout extraCards = new CardLayout();
    private final JPanel extra = new JPanel(extraCards);
    private final JLabel extraCaption = Ui.muted("Coverage topics (comma separated)");

    public TaskForm(AppContext ctx, StudyItem existing, Integer presetSubjectId) {
        this.ctx = ctx;
        this.existing = existing;

        for (Subject s : ctx.planner().getAllSubjects()) subject.addItem(new Option<>(s, s.getName()));
        for (TaskType t : TaskType.values()) type.addItem(new Option<>(t, t.getLabel()));
        String[] levels = {"1 - Very easy", "2 - Easy", "3 - Medium", "4 - Hard", "5 - Very hard"};
        for (int i = 1; i <= 5; i++) difficulty.addItem(new Option<>(i, levels[i - 1]));
        for (TaskStatus s : TaskStatus.values()) status.addItem(new Option<>(s, s.getLabel()));
        difficulty.setSelectedIndex(2);
        deadline.setDate(ctx.today().plusDays(7));

        if (existing != null) load(existing);
        else if (presetSubjectId != null) select(subject, c -> c.value().getId() == presetSubjectId);
        if (existing != null) { subject.setEnabled(false); type.setEnabled(false); }

        extra.setOpaque(false);
        extra.add(wrapField(topics), TaskType.EXAM.name());
        extra.add(wrapField(format), TaskType.ASSIGNMENT.name());
        extra.add(wrapField(coverage), TaskType.QUIZ.name());
        extra.add(wrapField(pages), TaskType.READING_TASK.name());
        type.addActionListener(e -> showExtraFor(selectedType()));
        showExtraFor(selectedType());

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.insets = new Insets(0, 0, 14, 0);
        c.gridy = 0; c.gridx = 0; c.insets = new Insets(0, 0, 14, 7); grid.add(Ui.field("Subject", subject), c);
        c.gridx = 1; c.insets = new Insets(0, 7, 14, 0); grid.add(Ui.field("Type", type), c);
        c.gridy = 1; c.gridx = 0; c.gridwidth = 2; c.insets = new Insets(0, 0, 14, 0); grid.add(Ui.field("Title", title), c);
        c.gridwidth = 1;
        c.gridy = 2; c.gridx = 0; c.insets = new Insets(0, 0, 14, 7); grid.add(Ui.field("Deadline", deadline), c);
        c.gridx = 1; c.insets = new Insets(0, 7, 14, 0); grid.add(Ui.field("Estimated study hours", hours), c);
        c.gridy = 3; c.gridx = 0; c.insets = new Insets(0, 0, 14, 7); grid.add(Ui.field("Difficulty", difficulty), c);
        c.gridx = 1; c.insets = new Insets(0, 7, 14, 0);
        if (existing != null) grid.add(Ui.field("Status", status), c); else grid.add(Box.createGlue(), c);
        c.gridy = 4; c.gridx = 0; c.gridwidth = 2; c.insets = new Insets(0, 0, 0, 0);
        JPanel extraBlock = Ui.vbox();
        Ui.addAll(extraBlock, extraCaption, Ui.vgap(6), extra);
        grid.add(extraBlock, c);
        add(grid, BorderLayout.CENTER);
        setPreferredSize(new Dimension(520, grid.getPreferredSize().height));
    }

    private static JComponent wrapField(JComponent f) {
        JPanel p = Ui.transparent(new BorderLayout());
        p.add(f, BorderLayout.NORTH);
        return p;
    }

    private void load(StudyItem t) {
        select(subject, c -> c.value().getId() == t.getSubject().getId());
        select(type, c -> c.value() == t.getTaskType());
        title.setText(t.getTitle());
        deadline.setDate(t.getDeadline());
        hours.setText(String.valueOf(t.getEstimatedHours()));
        select(difficulty, c -> c.value() == t.getDifficulty());
        select(status, c -> c.value() == t.getStatus());
        if (t instanceof Exam) topics.setText(String.join(", ", ((Exam) t).getCoverageTopics()));
        if (t instanceof Assignment) format.setText(((Assignment) t).getSubmissionFormat().equals("Not specified") ? "" : ((Assignment) t).getSubmissionFormat());
        if (t instanceof Quiz) coverage.setText(((Quiz) t).getCoverage().equals("Not specified") ? "" : ((Quiz) t).getCoverage());
        if (t instanceof ReadingTask) pages.setText(((ReadingTask) t).getPagesToRead() == 0 ? "" : String.valueOf(((ReadingTask) t).getPagesToRead()));
    }

    private static <T> void select(JComboBox<Option<T>> box, java.util.function.Predicate<Option<T>> match) {
        for (int i = 0; i < box.getItemCount(); i++) if (match.test(box.getItemAt(i))) { box.setSelectedIndex(i); return; }
    }

    private TaskType selectedType() { return type.getItemAt(type.getSelectedIndex()).value(); }

    private void showExtraFor(TaskType t) {
        extraCards.show(extra, t.name());
        switch (t) {
            case EXAM: extraCaption.setText("Coverage topics (comma separated)"); break;
            case ASSIGNMENT: extraCaption.setText("Submission format"); break;
            case QUIZ: extraCaption.setText("Coverage"); break;
            default: extraCaption.setText("Pages to read");
        }
    }

    // ----- test hooks -----
    public DarkComboBox<Option<Subject>> subjectBox() { return subject; }
    public DarkComboBox<Option<TaskType>> typeBox() { return type; }
    public DarkTextField titleField() { return title; }
    public DateField deadlineField() { return deadline; }
    public DarkTextField hoursField() { return hours; }
    public DarkComboBox<Option<Integer>> difficultyBox() { return difficulty; }
    public DarkComboBox<Option<TaskStatus>> statusBox() { return status; }
    public DarkTextField topicsField() { return topics; }
    public DarkTextField formatField() { return format; }
    public DarkTextField coverageField() { return coverage; }
    public DarkTextField pagesField() { return pages; }

    @Override public void submit() throws StudyBuddyException {
        StudyPlanner planner = ctx.planner();
        String name = title.getText();
        LocalDate due = deadline.getDate();
        double h = Fields.parseNumber(hours.getText(), "Estimated hours");
        int diff = difficulty.getItemAt(difficulty.getSelectedIndex()).value();
        List<String> topicList = new ArrayList<>(Arrays.asList(topics.getText().split(",")));
        int pageCount = pages.getText().trim().isEmpty() ? 0 : Fields.parseInt(pages.getText(), "Pages");

        if (existing == null) {
            if (subject.getItemCount() == 0) throw new InvalidInputException("Add a subject first.");
            int subjectId = subject.getItemAt(subject.getSelectedIndex()).value().getId();
            switch (selectedType()) {
                case EXAM: planner.addExam(subjectId, name, due, h, diff, topicList); break;
                case ASSIGNMENT: planner.addAssignment(subjectId, name, due, h, diff, format.getText()); break;
                case QUIZ: planner.addQuiz(subjectId, name, due, h, diff, coverage.getText()); break;
                default: planner.addReadingTask(subjectId, name, due, h, diff, pageCount);
            }
        } else {
            if (pageCount < 0) throw new InvalidInputException("Pages to read cannot be negative.");
            planner.editTask(existing.getId(), name, due, h, diff);
            if (existing instanceof Exam) ((Exam) existing).setCoverageTopics(topicList);
            if (existing instanceof Assignment) ((Assignment) existing).setSubmissionFormat(format.getText());
            if (existing instanceof Quiz) ((Quiz) existing).setCoverage(coverage.getText());
            if (existing instanceof ReadingTask) ((ReadingTask) existing).setPagesToRead(pageCount);
            TaskStatus wanted = status.getItemAt(status.getSelectedIndex()).value();
            if (wanted != existing.getStatus() && wanted != TaskStatus.OVERDUE) planner.updateTaskStatus(existing.getId(), wanted);
        }
        ctx.dataChanged();
        ctx.toast(existing == null ? "Task added" : "Task updated");
    }

    /** Opens the add (existing == null) or edit dialog. Returns true if something was saved. */
    public static boolean show(AppContext ctx, StudyItem existing, Integer presetSubjectId) {
        if (existing == null && ctx.planner().getAllSubjects().isEmpty()) {
            ctx.ui().info("Add a subject first", "Tasks belong to a subject. Create a subject on the Subjects page, then add your task.");
            return false;
        }
        return ctx.ui().showForm(existing == null ? "Add task" : "Edit task", new TaskForm(ctx, existing, presetSubjectId),
                existing == null ? "Add task" : "Save changes");
    }
}
