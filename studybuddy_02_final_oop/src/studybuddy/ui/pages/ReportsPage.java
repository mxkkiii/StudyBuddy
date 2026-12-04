package studybuddy.ui.pages;

import studybuddy.exception.StudyBuddyException;
import studybuddy.model.StudySession;
import studybuddy.report.CSVExporter;
import studybuddy.report.ProgressReport;
import studybuddy.report.PythonReportResult;
import studybuddy.report.PythonReportRunner;
import studybuddy.ui.*;
import studybuddy.ui.components.*;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Progress overview for any date range, with CSV export and the Python report. Numbers come from ProgressReport. */
public class ReportsPage extends Page {
    private final DateField startField = new DateField("Start date");
    private final DateField endField = new DateField("End date");
    private final JLabel error = Ui.errorLabel();
    private final StatCard hoursCard = new StatCard("Total Study Hours", Icons.Kind.CLOCK, Theme.ACCENT);
    private final StatCard doneCard = new StatCard("Completed Tasks", Icons.Kind.CHECK, Theme.SUCCESS);
    private final StatCard pendingCard = new StatCard("Pending Tasks", Icons.Kind.TASKS, Theme.WARNING);
    private final StatCard overdueCard = new StatCard("Overdue Tasks", Icons.Kind.WARNING, Theme.DANGER);
    private final BarChart chart = new BarChart();
    private final DefaultTableModel model = Tables.readOnly("Date", "Subject", "Task", "Hours");
    private final JTable table = new JTable(model);
    private final JPanel emptyNote = Ui.transparent(new BorderLayout());
    private final DarkButton pythonButton = new DarkButton("Generate Python report", DarkButton.Style.PRIMARY, Icons.Kind.PLAY);
    private final Card pythonCard = new Card(22);
    private final JTextArea pythonText = new JTextArea();
    private ProgressReport report;

    public ReportsPage(AppContext ctx) {
        super(ctx);
        startField.setDate(ctx.today().minusDays(6));
        endField.setDate(ctx.today());
        error.setVisible(false);
        Tables.style(table);
        Tables.widths(table, 70, 100, 170, 60);
        Tables.align(table, 3, SwingConstants.RIGHT);

        // ----- controls -----
        DarkButton last7 = new DarkButton("Last 7 days", DarkButton.Style.SECONDARY);
        DarkButton last30 = new DarkButton("Last 30 days", DarkButton.Style.SECONDARY);
        DarkButton thisWeek = new DarkButton("This week", DarkButton.Style.SECONDARY);
        last7.addActionListener(e -> setRange(ctx.today().minusDays(6), ctx.today()));
        last30.addActionListener(e -> setRange(ctx.today().minusDays(29), ctx.today()));
        thisWeek.addActionListener(e -> setRange(ctx.today().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)), ctx.today()));
        DarkButton apply = new DarkButton("Apply", DarkButton.Style.SECONDARY);
        apply.addActionListener(e -> apply());
        DarkButton export = new DarkButton("Export CSV", DarkButton.Style.SECONDARY, Icons.Kind.DOWNLOAD);
        export.addActionListener(e -> exportCsv());
        pythonButton.addActionListener(e -> generatePython());
        startField.setPreferredSize(new Dimension(130, 38));
        endField.setPreferredSize(new Dimension(130, 38));

        JPanel quick = Ui.transparent(new FlowLayout(FlowLayout.LEFT, 8, 0));
        quick.add(last7);
        quick.add(last30);
        quick.add(thisWeek);
        quick.add(Ui.hgap(10));
        quick.add(Ui.muted("From"));
        quick.add(startField);
        quick.add(Ui.muted("to"));
        quick.add(endField);
        quick.add(apply);
        JPanel actions = Ui.transparent(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.add(export);
        actions.add(pythonButton);
        Card controls = new Card(16);
        JPanel controlBox = Ui.vbox();
        Ui.addAll(controlBox, quick, error);
        controls.add(controlBox, BorderLayout.CENTER);
        controls.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel stats = new JPanel(new GridLayout(1, 4, 16, 0));
        stats.setOpaque(false);
        stats.add(hoursCard);
        stats.add(doneCard);
        stats.add(pendingCard);
        stats.add(overdueCard);
        stats.setAlignmentX(Component.LEFT_ALIGNMENT);

        Card chartCard = new Card(22);
        JPanel chartBox = Ui.vbox();
        Ui.addAll(chartBox, Ui.heading("Study hours per subject"), Ui.vgap(8));
        chart.setAlignmentX(Component.LEFT_ALIGNMENT);
        chartBox.add(chart);
        chartCard.add(chartBox, BorderLayout.NORTH);

        Card sessionsCard = new Card(22);
        JPanel sessionBox = Ui.vbox();
        emptyNote.add(Rows.empty("No study sessions were recorded in this period."), BorderLayout.NORTH);
        JPanel tablePart = Ui.transparent(new BorderLayout());
        tablePart.add(Tables.panel(table), BorderLayout.NORTH);
        tablePart.add(emptyNote, BorderLayout.CENTER);
        tablePart.setAlignmentX(Component.LEFT_ALIGNMENT);
        Ui.addAll(sessionBox, Ui.heading("Study session history"), Ui.vgap(6), tablePart);
        sessionsCard.add(sessionBox, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(1, 2, 16, 0));
        grid.setOpaque(false);
        grid.add(chartCard);
        grid.add(sessionsCard);
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);

        pythonText.setEditable(false);
        pythonText.setOpaque(false);
        pythonText.setForeground(Theme.TEXT_SECONDARY);
        pythonText.setFont(Theme.mono(12));
        pythonCard.setVisible(false);
        pythonCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        Ui.addAll(body, header("Progress Reports", "See how much you studied and how your tasks are going.", actions), controls, Ui.vgap(16), stats,
                Ui.vgap(16), grid, Ui.vgap(16), pythonCard);
    }

    @Override public String title() { return "Progress Reports"; }

    // ----- test hooks -----
    public DateField startField() { return startField; }
    public DateField endField() { return endField; }
    public ProgressReport report() { return report; }
    public StatCard hoursCard() { return hoursCard; }
    public StatCard doneCard() { return doneCard; }
    public StatCard pendingCard() { return pendingCard; }
    public StatCard overdueCard() { return overdueCard; }
    public BarChart chart() { return chart; }
    public JTable table() { return table; }
    public String errorText() { return error.getText().trim(); }
    public DarkButton pythonButton() { return pythonButton; }
    public boolean pythonCardVisible() { return pythonCard.isVisible(); }
    public String pythonOutput() { return pythonText.getText(); }

    @Override public void refresh() { apply(); }

    private void setRange(LocalDate start, LocalDate end) {
        startField.setDate(start);
        endField.setDate(end);
        apply();
    }

    /** Builds the report for the chosen range with the existing ProgressReport class. */
    public void apply() {
        try {
            report = new ProgressReport(ctx.student(), startField.getDate(), endField.getDate(), ctx.today());
            Ui.setError(error, null);
        } catch (StudyBuddyException e) {
            Ui.setError(error, e.getMessage());
            return;
        }
        hoursCard.set(String.format(Locale.ROOT, "%.1f", report.getTotalHours()), report.getSessions().size() + " sessions in range");
        doneCard.set(String.valueOf(report.getCompletedTasks()), "all time");
        pendingCard.set(String.valueOf(report.getPendingTasks()), "not yet due");
        overdueCard.set(String.valueOf(report.getOverdueTasks()), report.getOverdueTasks() == 0 ? "All caught up" : "Needs attention");
        chart.setData(report.getHoursPerSubject(), "No study hours recorded in this period.");
        model.setRowCount(0);
        List<StudySession> sessions = new ArrayList<>(report.getSessions());
        java.util.Collections.reverse(sessions);
        for (StudySession s : sessions) model.addRow(new Object[]{Ui.compactDate(s.getDate()), s.getSubjectName(), s.getTask().getTitle(), Ui.hours(s.getHours())});
        emptyNote.setVisible(sessions.isEmpty());
        body.revalidate();
        body.repaint();
    }

    // ------------------------------------------------------------------ CSV
    private void exportCsv() {
        if (report == null) return;
        Path dir = ctx.ui().chooseDirectory("Choose where to save the CSV files", ctx.exportDirectory());
        if (dir != null) exportTo(dir);
    }

    /** Writes the report's CSV files with the existing CSVExporter. */
    public List<Path> exportTo(Path dir) {
        List<Path> files = new ArrayList<>();
        if (report == null) return files;
        if (ctx.perform(() -> files.addAll(new CSVExporter(dir).exportWeeklyReport(report)))) {
            ctx.toast("Exported " + files.size() + " CSV files");
            ctx.ui().info("CSV export finished", files.size() + " files were saved to " + dir + ".");
        }
        return files;
    }

    // ------------------------------------------------------------------ Python report
    /** Exports the CSV files and runs python/weekly_report.py through the existing PythonReportRunner (blocking). */
    public PythonReportResult runPythonReportBlocking() throws StudyBuddyException {
        if (report == null) apply();
        new CSVExporter(ctx.exportDirectory()).exportWeeklyReport(report);
        return new PythonReportRunner(ctx.pythonScript()).run(ctx.exportDirectory());
    }

    private void generatePython() {
        pythonButton.setEnabled(false);
        pythonButton.setText("Generating...");
        new SwingWorker<PythonReportResult, Void>() {
            @Override protected PythonReportResult doInBackground() throws Exception { return runPythonReportBlocking(); }

            @Override protected void done() {
                pythonButton.setEnabled(true);
                pythonButton.setText("Generate Python report");
                try {
                    showPython(get());
                } catch (Exception e) {
                    Throwable cause = e.getCause() != null ? e.getCause() : e;
                    ctx.ui().error("The Python report could not be created", cause.getMessage());
                }
            }
        }.execute();
    }

    public void showPython(PythonReportResult result) {
        pythonCard.removeAll();
        JPanel box = Ui.vbox();
        Ui.addAll(box, Ui.heading("Python weekly report"), Ui.vgap(4), Ui.muted("Created by python/weekly_report.py from the exported CSV files."), Ui.vgap(14));
        if (result.hasChart()) {
            try {
                BufferedImage img = ImageIO.read(result.getChartPath().toFile());
                int w = Math.min(640, img.getWidth());
                Image scaled = img.getScaledInstance(w, img.getHeight() * w / img.getWidth(), Image.SCALE_SMOOTH);
                JLabel pic = new JLabel(new ImageIcon(scaled));
                pic.setAlignmentX(Component.LEFT_ALIGNMENT);
                box.add(pic);
                box.add(Ui.vgap(14));
            } catch (Exception e) {
                box.add(Ui.muted("The chart image could not be shown: " + e.getMessage()));
            }
        } else if (result.isSuccess()) {
            box.add(Ui.muted("No chart was created (matplotlib is not installed). The text report is shown below."));
            box.add(Ui.vgap(10));
        }
        pythonText.setText(result.isSuccess() ? result.getOutput().trim() : "The script reported a problem:\n" + result.getOutput().trim());
        JScrollPane sp = new JScrollPane(pythonText);
        Scroll.style(sp);
        sp.setPreferredSize(new Dimension(100, 240));
        sp.setAlignmentX(Component.LEFT_ALIGNMENT);
        box.add(sp);
        pythonCard.add(box, BorderLayout.NORTH);
        pythonCard.setVisible(true);
        pythonCard.revalidate();
        pythonCard.repaint();
        body.revalidate();
    }
}
