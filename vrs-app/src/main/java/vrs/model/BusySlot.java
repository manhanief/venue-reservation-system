package vrs.model;

import java.time.LocalDateTime;
import vrs.util.AppClock;

/** A time range that blocks a venue: an Approved reservation or a blocked period. */
public class BusySlot {

    public enum Kind { BOOKED, BLOCKED }

    private final long venueId;
    private final LocalDateTime start;
    private final LocalDateTime end;
    private final Kind kind;
    private final String label;

    public BusySlot(long venueId, LocalDateTime start, LocalDateTime end, Kind kind, String label) {
        this.venueId = venueId;
        this.start = start;
        this.end = end;
        this.kind = kind;
        this.label = label;
    }

    public long getVenueId() { return venueId; }
    public LocalDateTime getStart() { return start; }
    public LocalDateTime getEnd() { return end; }
    public Kind getKind() { return kind; }
    public String getLabel() { return label; }

    public boolean isBlocked() {
        return kind == Kind.BLOCKED;
    }

    /** e.g. "08:00–13:00", or "08:00–6 Dec 18:00" when the slot ends on a later day. */
    public String getTimeRange() {
        if (!start.toLocalDate().equals(end.toLocalDate())) {
            return AppClock.time(start) + "–" + end.getDayOfMonth() + " "
                    + end.getMonth().getDisplayName(java.time.format.TextStyle.SHORT, java.util.Locale.ENGLISH)
                    + " " + AppClock.time(end);
        }
        return AppClock.time(start) + "–" + AppClock.time(end);
    }

    /** The VRS overlap rule: a.start < b.end AND a.end > b.start (touching ranges do not clash). */
    public static boolean overlaps(LocalDateTime aStart, LocalDateTime aEnd, LocalDateTime bStart, LocalDateTime bEnd) {
        return aStart.isBefore(bEnd) && aEnd.isAfter(bStart);
    }
}
