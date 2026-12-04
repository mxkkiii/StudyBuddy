package studybuddy.ui;

import studybuddy.exception.InvalidInputException;
import studybuddy.model.Student;
import studybuddy.storage.FileManager;
import studybuddy.storage.LoadResult;
import studybuddy.ui.forms.WelcomeForm;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Starts the graphical StudyBuddy.
 *   java -cp out studybuddy.ui.StudyBuddyApp            (data folder "data")
 *   java -cp out studybuddy.ui.StudyBuddyApp myfolder   (another data folder)
 * Run it from the project folder so python/weekly_report.py can be found.
 */
public class StudyBuddyApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> start(args));
    }

    private static void start(String[] args) {
        Theme.install();
        Path dataDir = Paths.get(args.length > 0 ? args[0] : "data");
        Path script = Paths.get("python", "weekly_report.py");
        Path export = Paths.get("export");

        JFrame frame = new JFrame("StudyBuddy");
        frame.getContentPane().setBackground(Theme.BG);
        frame.setIconImage(logo());
        SwingPrompter prompter = new SwingPrompter(frame::getContentPane);

        FileManager files = new FileManager(dataDir);
        LoadResult loaded = files.load();
        Student student = loaded.getStudent();
        if (loaded.isEmpty()) {
            WelcomeForm form = new WelcomeForm();
            if (!prompter.showForm("Welcome to StudyBuddy", form, "Get started")) System.exit(0);
            student = form.student();
        }
        AppContext ctx;
        try {
            ctx = new AppContext(student, files, script, export);
        } catch (InvalidInputException e) {
            prompter.error("StudyBuddy could not start", e.getMessage());
            return;
        }
        ctx.setPrompter(prompter);
        ctx.planner().refreshAll(ctx.today());
        if (loaded.isEmpty()) ctx.save();

        AppShell shell = new AppShell(ctx);
        frame.setContentPane(shell);
        frame.setMinimumSize(new Dimension(1100, 700));
        frame.setSize(1360, 860);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        AppContext finalCtx = ctx;
        frame.addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) {
                finalCtx.save();
                frame.dispose();
                System.exit(0);
            }
        });
        frame.setVisible(true);

        if (loaded.hasWarnings()) {
            StringBuilder sb = new StringBuilder("Some saved data could not be read and was skipped. The original files were kept with the ending .corrupt.\n\n");
            int shown = 0;
            for (String w : loaded.getWarnings()) { if (shown++ == 6) { sb.append("..."); break; } sb.append("• ").append(w).append('\n'); }
            prompter.info("Some data was skipped", sb.toString());
        }
    }

    private static Image logo() {
        BufferedImage img = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = Theme.smooth(img.getGraphics());
        Icons.paint(g, Icons.Kind.LOGO, 0, 0, 64, Theme.ACCENT);
        g.dispose();
        return img;
    }
}
