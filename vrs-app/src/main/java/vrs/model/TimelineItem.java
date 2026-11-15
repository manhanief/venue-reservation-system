package vrs.model;

import java.time.LocalDateTime;
import java.util.Locale;

/**
 * One coloured block on the day timeline (08:00–22:00) of the venue detail page.
 * left/width are percentages of the timeline width.
 */
public class TimelineItem {

    public static final int OPEN_HOUR = 8;
    public static final int CLOSE_HOUR = 22;

    private final double left;
    private final double width;
    private final String css;
    private final String label;

    public TimelineItem(double left, double width, String css, String label) {
        this.left = left;
        this.width = width;
        this.css = css;
        this.label = label;
    }

    /** Clips [start, end) to the visible window of that day; returns null if nothing is visible. */
    public static TimelineItem of(LocalDateTime start, LocalDateTime end, java.time.LocalDate day, String css, String label) {
        LocalDateTime open = day.atTime(OPEN_HOUR, 0);
        LocalDateTime close = day.atTime(CLOSE_HOUR, 0);
        LocalDateTime s = start.isBefore(open) ? open : start;
        LocalDateTime e = end.isAfter(close) ? close : end;
        if (!s.isBefore(e)) {
            return null;
        }
        double total = (CLOSE_HOUR - OPEN_HOUR) * 60.0;
        double left = java.time.Duration.between(open, s).toMinutes() / total * 100;
        double width = java.time.Duration.between(s, e).toMinutes() / total * 100;
        return new TimelineItem(left, width, css, label);
    }

    /** Inline style, e.g. "left:35.714%;width:21.429%". Numbers only, safe to print. */
    public String getStyle() {
        return String.format(Locale.ROOT, "left:%.3f%%;width:%.3f%%", left, width);
    }

    public String getCss() { return css; }
    public String getLabel() { return label; }
}
