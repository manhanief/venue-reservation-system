package vrs.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** One place for "now" and for date/time formats used on every page. */
public final class AppClock {

    public static final ZoneId ZONE = ZoneId.of("Asia/Kuala_Lumpur");

    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("EEE, d MMM yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm", Locale.ENGLISH);

    private AppClock() {
    }

    public static LocalDate today() {
        return LocalDate.now(ZONE);
    }

    public static LocalDateTime now() {
        return LocalDateTime.now(ZONE);
    }

    /** e.g. "Fri, 20 Nov 2026" */
    public static String day(LocalDate d) {
        return d == null ? "" : DAY.format(d);
    }

    /** e.g. "14:00" */
    public static String time(LocalDateTime t) {
        return t == null ? "" : TIME.format(t);
    }
}
