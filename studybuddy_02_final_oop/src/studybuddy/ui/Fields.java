package studybuddy.ui;

import studybuddy.exception.InvalidInputException;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/** Parsing of text typed into form fields. Problems are reported with the backend's own exception type. */
public final class Fields {
    private Fields() { }

    /** Accepts yyyy-MM-dd, "today", "tomorrow" or +N (days from today). */
    public static LocalDate parseDate(String text, String fieldName) throws InvalidInputException {
        String t = text == null ? "" : text.trim().toLowerCase(Locale.ROOT);
        if (t.isEmpty()) throw new InvalidInputException(fieldName + " is required.");
        try {
            if (t.equals("today")) return LocalDate.now();
            if (t.equals("tomorrow")) return LocalDate.now().plusDays(1);
            if (t.startsWith("+")) return LocalDate.now().plusDays(Long.parseLong(t.substring(1)));
            return LocalDate.parse(t);
        } catch (NumberFormatException | DateTimeParseException e) {
            throw new InvalidInputException(fieldName + " must look like 2026-12-05 (or 'today', 'tomorrow', '+3').");
        }
    }

    public static double parseNumber(String text, String fieldName) throws InvalidInputException {
        try {
            return Double.parseDouble(text.trim().replace(',', '.'));
        } catch (NumberFormatException | NullPointerException e) {
            throw new InvalidInputException(fieldName + " must be a number.");
        }
    }

    public static int parseInt(String text, String fieldName) throws InvalidInputException {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException | NullPointerException e) {
            throw new InvalidInputException(fieldName + " must be a whole number.");
        }
    }
}
