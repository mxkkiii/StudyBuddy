package studybuddy.ui.components;

import studybuddy.exception.InvalidInputException;
import studybuddy.ui.Fields;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.time.LocalDate;

/** A text field for dates. Up/Down arrow keys move the date by one day. */
public class DateField extends DarkTextField {
    private final String caption;

    public DateField(String caption) {
        this.caption = caption;
        placeholder("yyyy-MM-dd");
        addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() != KeyEvent.VK_UP && e.getKeyCode() != KeyEvent.VK_DOWN) return;
                try {
                    LocalDate d = Fields.parseDate(getText(), caption);
                    setDate(d.plusDays(e.getKeyCode() == KeyEvent.VK_UP ? 1 : -1));
                } catch (InvalidInputException ignored) {
                    setDate(LocalDate.now());
                }
            }
        });
    }

    public DateField(String caption, LocalDate initial) {
        this(caption);
        setDate(initial);
    }

    public void setDate(LocalDate date) { setText(date == null ? "" : date.toString()); }

    /** Parses the text; throws InvalidInputException with a friendly message when it is not a date. */
    public LocalDate getDate() throws InvalidInputException { return Fields.parseDate(getText(), caption); }
}
