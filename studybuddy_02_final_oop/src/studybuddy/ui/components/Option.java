package studybuddy.ui.components;

/** An item for a combo box: a value with the text to show (null value = "All"). */
public class Option<T> {
    private final T value;
    private final String label;

    public Option(T value, String label) {
        this.value = value;
        this.label = label;
    }

    public T value() { return value; }

    @Override public String toString() { return label; }
}
