package studybuddy.ui;

import studybuddy.exception.InvalidInputException;
import studybuddy.exception.StudyBuddyException;
import studybuddy.model.Student;
import studybuddy.model.StudyPlanner;
import studybuddy.scheduling.PriorityScheduler;
import studybuddy.simulation.WhatIfSimulator;
import studybuddy.storage.FileManager;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * The one place where the UI meets the backend. Pages ask this object for the planner, the scheduler and the
 * simulator, and call dataChanged() after they change something (this saves to disk and refreshes the screen).
 */
public class AppContext {
    /** An action that may fail with a backend exception. */
    public interface Action { void run() throws StudyBuddyException; }

    private final Student student;
    private final FileManager files;
    private final PriorityScheduler scheduler = new PriorityScheduler();
    private final WhatIfSimulator simulator;
    private final Path pythonScript;
    private final Path exportDirectory;
    private final List<Runnable> listeners = new ArrayList<>();
    private Prompter prompter;
    private Consumer<String> toastSink = s -> { };

    public AppContext(Student student, FileManager files, Path pythonScript, Path exportDirectory) throws InvalidInputException {
        this.student = student;
        this.files = files;
        this.pythonScript = pythonScript;
        this.exportDirectory = exportDirectory;
        this.simulator = new WhatIfSimulator(student.getPlanner());
    }

    public Student student() { return student; }
    public StudyPlanner planner() { return student.getPlanner(); }
    public FileManager files() { return files; }
    public PriorityScheduler scheduler() { return scheduler; }
    public WhatIfSimulator simulator() { return simulator; }
    public Path pythonScript() { return pythonScript; }
    public Path exportDirectory() { return exportDirectory; }
    public LocalDate today() { return LocalDate.now(); }

    public Prompter ui() { return prompter; }
    public void setPrompter(Prompter prompter) { this.prompter = prompter; }

    public void addChangeListener(Runnable r) { listeners.add(r); }
    public void setToastSink(Consumer<String> sink) { this.toastSink = sink; }
    public void toast(String message) { toastSink.accept(message); }

    /** Call after changing planner data: refreshes statuses and priorities, saves to the data files, updates the screen. */
    public void dataChanged() {
        planner().refreshAll(today());
        save();
        fireChanged();
    }

    /** Redraws the screen without saving (for changes that are not stored in the data files). */
    public void fireChanged() {
        for (Runnable r : new ArrayList<>(listeners)) r.run();
    }

    public boolean save() {
        try {
            files.save(student);
            return true;
        } catch (StudyBuddyException e) {
            prompter.error("Could not save your data", e.getMessage());
            return false;
        }
    }

    /** Runs a backend action; a backend exception becomes an error dialog. Returns true on success. */
    public boolean perform(Action action) {
        try {
            action.run();
            return true;
        } catch (StudyBuddyException e) {
            prompter.error("That did not work", e.getMessage());
            return false;
        }
    }
}
