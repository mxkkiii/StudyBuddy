package studybuddy.ui;

/** The sidebar destinations. */
public enum Nav {
    DASHBOARD("Dashboard", Icons.Kind.DASHBOARD),
    SUBJECTS("Subjects", Icons.Kind.SUBJECTS),
    TASKS("Tasks", Icons.Kind.TASKS),
    SCHEDULE("Study Schedule", Icons.Kind.SCHEDULE),
    SESSIONS("Study Sessions", Icons.Kind.SESSIONS),
    REPORTS("Progress Reports", Icons.Kind.REPORTS),
    SIMULATOR("What-If Simulator", Icons.Kind.SIMULATOR),
    SETTINGS("Settings", Icons.Kind.SETTINGS);

    private final String label;
    private final Icons.Kind icon;

    Nav(String label, Icons.Kind icon) { this.label = label; this.icon = icon; }

    public String label() { return label; }
    public Icons.Kind icon() { return icon; }
}
