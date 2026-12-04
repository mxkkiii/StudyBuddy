package studybuddy.ui.forms;

import studybuddy.exception.StudyBuddyException;
import studybuddy.model.Subject;
import studybuddy.ui.AppContext;
import studybuddy.ui.FormPanel;
import studybuddy.ui.Ui;
import studybuddy.ui.components.DarkTextField;

import javax.swing.*;
import java.awt.*;

/** Add or edit a subject. */
public class SubjectForm extends FormPanel {
    private final AppContext ctx;
    private final Subject existing;
    private final DarkTextField name = new DarkTextField().placeholder("e.g. Mathematics");
    private final DarkTextField description = new DarkTextField().placeholder("Optional");

    public SubjectForm(AppContext ctx, Subject existing) {
        this.ctx = ctx;
        this.existing = existing;
        if (existing != null) {
            name.setText(existing.getName());
            description.setText(existing.getDescription());
        }
        JPanel box = Ui.vbox();
        Ui.addAll(box, Ui.field("Subject name", name), Ui.vgap(14), Ui.field("Description", description));
        add(box, BorderLayout.CENTER);
        setPreferredSize(new Dimension(380, box.getPreferredSize().height));
    }

    public DarkTextField nameField() { return name; }
    public DarkTextField descriptionField() { return description; }

    @Override public void submit() throws StudyBuddyException {
        if (existing == null) ctx.planner().addSubject(name.getText(), description.getText());
        else ctx.planner().editSubject(existing.getId(), name.getText(), description.getText());
        ctx.dataChanged();
        ctx.toast(existing == null ? "Subject added" : "Subject updated");
    }

    public static boolean show(AppContext ctx, Subject existing) {
        return ctx.ui().showForm(existing == null ? "Add subject" : "Edit subject", new SubjectForm(ctx, existing),
                existing == null ? "Add subject" : "Save changes");
    }
}
