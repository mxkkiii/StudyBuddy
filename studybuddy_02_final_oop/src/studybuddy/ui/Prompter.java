package studybuddy.ui;

import java.nio.file.Path;

/**
 * Everything the UI needs from the user besides normal page controls: confirmations, messages and forms.
 * SwingPrompter shows real dialogs; tests use a scripted implementation.
 */
public interface Prompter {
    boolean confirm(String title, String message, String confirmLabel, boolean danger);

    void error(String title, String message);

    void info(String title, String message);

    /** Shows the form in a dialog. Returns true when it was submitted successfully. */
    boolean showForm(String title, FormPanel form, String submitLabel);

    /** Lets the user pick a folder; returns null when cancelled. */
    Path chooseDirectory(String title, Path start);
}
