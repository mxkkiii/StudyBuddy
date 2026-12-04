package studybuddy.ui;

import studybuddy.exception.StudyBuddyException;
import studybuddy.ui.components.Card;
import studybuddy.ui.components.DarkButton;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.nio.file.Path;
import java.util.function.Supplier;

/** Dark dialogs for forms, confirmations and messages. */
public class SwingPrompter implements Prompter {
    private final Supplier<Component> parent;

    public SwingPrompter(Supplier<Component> parent) { this.parent = parent; }

    private JDialog newDialog(String title) {
        Window owner = SwingUtilities.getWindowAncestor(parent.get());
        JDialog d = new JDialog(owner, title, Dialog.ModalityType.APPLICATION_MODAL);
        d.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        d.getContentPane().setBackground(Theme.CARD);
        d.getRootPane().registerKeyboardAction(e -> d.dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        return d;
    }

    private void show(JDialog d) {
        d.pack();
        d.setMinimumSize(new Dimension(380, 0));
        d.setLocationRelativeTo(parent.get());
        d.setVisible(true);
    }

    @Override public boolean showForm(String title, FormPanel form, String submitLabel) {
        JDialog d = newDialog(title);
        boolean[] ok = {false};
        DarkButton cancel = new DarkButton("Cancel", DarkButton.Style.SECONDARY);
        DarkButton save = new DarkButton(submitLabel, DarkButton.Style.PRIMARY);
        cancel.addActionListener(e -> d.dispose());
        save.addActionListener(e -> {
            try {
                form.submit();
                ok[0] = true;
                d.dispose();
            } catch (StudyBuddyException ex) {
                form.showError(ex.getMessage());
                d.pack();
            }
        });
        JPanel buttons = Ui.transparent(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.add(cancel);
        buttons.add(save);
        JPanel south = Ui.vbox();
        Ui.addAll(south, Ui.vgap(6), form.errorLabel(), Ui.vgap(8), buttons);
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.CARD);
        root.setBorder(new EmptyBorder(22, 24, 20, 24));
        root.add(Ui.title(title), BorderLayout.NORTH);
        JPanel mid = Ui.transparent(new BorderLayout());
        mid.setBorder(new EmptyBorder(16, 0, 0, 0));
        mid.add(form, BorderLayout.CENTER);
        root.add(mid, BorderLayout.CENTER);
        root.add(south, BorderLayout.SOUTH);
        d.setContentPane(root);
        d.getRootPane().setDefaultButton(save);
        show(d);
        return ok[0];
    }

    private boolean message(String title, String text, String yes, String no, boolean danger) {
        JDialog d = newDialog(title);
        boolean[] result = {false};
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(Theme.CARD);
        root.setBorder(new EmptyBorder(22, 24, 20, 24));
        root.add(Ui.title(title), BorderLayout.NORTH);
        root.add(Ui.wrapped(text, Theme.TEXT_SECONDARY, 340), BorderLayout.CENTER);
        JPanel buttons = Ui.transparent(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        if (no != null) {
            DarkButton cancel = new DarkButton(no, DarkButton.Style.SECONDARY);
            cancel.addActionListener(e -> d.dispose());
            buttons.add(cancel);
        }
        DarkButton okButton = new DarkButton(yes, danger ? DarkButton.Style.DANGER : DarkButton.Style.PRIMARY);
        okButton.addActionListener(e -> { result[0] = true; d.dispose(); });
        buttons.add(okButton);
        root.add(buttons, BorderLayout.SOUTH);
        d.setContentPane(root);
        show(d);
        return result[0];
    }

    @Override public boolean confirm(String title, String text, String confirmLabel, boolean danger) {
        return message(title, text, confirmLabel, "Cancel", danger);
    }

    @Override public void error(String title, String text) { message(title, text, "OK", null, false); }

    @Override public void info(String title, String text) { message(title, text, "OK", null, false); }

    @Override public Path chooseDirectory(String title, Path start) {
        JFileChooser chooser = new JFileChooser(start == null ? null : start.toFile());
        chooser.setDialogTitle(title);
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        int r = chooser.showOpenDialog(parent.get());
        return r == JFileChooser.APPROVE_OPTION ? chooser.getSelectedFile().toPath() : null;
    }
}
