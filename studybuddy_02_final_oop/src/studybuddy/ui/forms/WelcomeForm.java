package studybuddy.ui.forms;

import studybuddy.exception.StudyBuddyException;
import studybuddy.model.Student;
import studybuddy.ui.FormPanel;
import studybuddy.ui.Ui;
import studybuddy.ui.components.DarkTextField;

import javax.swing.*;
import java.awt.*;

/** First start: asks for the student's name and course and creates the Student. */
public class WelcomeForm extends FormPanel {
    private final DarkTextField name = new DarkTextField().placeholder("Your name");
    private final DarkTextField course = new DarkTextField().placeholder("e.g. BS Computer Science (optional)");
    private Student student;

    public WelcomeForm() {
        JPanel box = Ui.vbox();
        Ui.addAll(box, Ui.muted("StudyBuddy keeps your subjects, tasks and study sessions in one place."), Ui.vgap(16),
                Ui.field("Your name", name), Ui.vgap(14), Ui.field("Course", course));
        add(box, BorderLayout.CENTER);
        setPreferredSize(new Dimension(420, box.getPreferredSize().height));
    }

    public DarkTextField nameField() { return name; }
    public DarkTextField courseField() { return course; }

    @Override public void submit() throws StudyBuddyException { student = new Student(name.getText(), course.getText()); }

    /** The student created by submit(), or null if the form was cancelled. */
    public Student student() { return student; }
}
