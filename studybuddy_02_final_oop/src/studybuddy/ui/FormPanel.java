package studybuddy.ui;

import studybuddy.exception.StudyBuddyException;

import javax.swing.*;
import java.awt.*;

/** The content of a dialog form. submit() applies the input through the backend and throws if something is invalid. */
public abstract class FormPanel extends JPanel {
    private final JLabel error = Ui.errorLabel();

    protected FormPanel() {
        super(new BorderLayout());
        setOpaque(false);
    }

    /** Validates and applies the form. Throw a StudyBuddyException to keep the dialog open with a message. */
    public abstract void submit() throws StudyBuddyException;

    public void showError(String message) { error.setText(message == null || message.isEmpty() ? " " : message); }

    public String getError() { return error.getText().trim(); }

    public JLabel errorLabel() { return error; }
}
