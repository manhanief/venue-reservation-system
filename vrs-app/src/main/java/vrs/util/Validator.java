package vrs.util;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

/**
 * Server-side validation helpers. The same rules are checked in the browser
 * (HTML5 attributes + regex), but the server never trusts the browser.
 */
public final class Validator {

    /** Same pattern as the login form's pattern attribute. */
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$");

    private Validator() {
    }

    public static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static boolean isEmail(String s) {
        return s != null && s.length() <= 120 && EMAIL.matcher(s.trim()).matches();
    }

    /** Parses a whole number, or returns null when the text is empty or not a number. */
    public static Integer toInt(String s) {
        if (isBlank(s)) {
            return null;
        }
        try {
            return Integer.valueOf(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Parses yyyy-MM-dd (the format of input type="date"), or returns null. */
    public static LocalDate toDate(String s) {
        if (isBlank(s)) {
            return null;
        }
        try {
            return LocalDate.parse(s.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /** Parses HH:mm (the format of input type="time"), or returns null. */
    public static java.time.LocalTime toTime(String s) {
        if (isBlank(s)) {
            return null;
        }
        try {
            return java.time.LocalTime.parse(s.trim().length() > 5 ? s.trim().substring(0, 5) : s.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /** Trims and limits user text before it is shown again in a form. */
    public static String clean(String s, int max) {
        if (s == null) {
            return "";
        }
        String t = s.trim();
        return t.length() > max ? t.substring(0, max) : t;
    }
}
