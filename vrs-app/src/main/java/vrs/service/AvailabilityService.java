package vrs.service;

import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import vrs.dao.ScheduleDao;
import vrs.model.BusySlot;
import vrs.model.TimelineItem;
import vrs.util.AppClock;

/**
 * The availability check (Flow 2, steps 2.9–2.15).
 * A slot is free when no APPROVED reservation and no blocked period of the venue overlaps it.
 */
public class AvailabilityService {

    private final ScheduleDao scheduleDao = new ScheduleDao();

    /** What the venue detail page shows for one day, plus the check result when a slot was asked for. */
    public static class DayView {
        private List<BusySlot> busy = List.of();
        private List<TimelineItem> timeline = new ArrayList<>();
        private BusySlot conflict;
        private boolean checked;
        private List<String[]> suggestions = new ArrayList<>();

        public List<BusySlot> getBusy() { return busy; }
        public List<TimelineItem> getTimeline() { return timeline; }
        public BusySlot getConflict() { return conflict; }
        public boolean isChecked() { return checked; }
        public boolean isAvailable() { return checked && conflict == null; }
        /** Each item is {start, end}, e.g. {"17:00", "20:00"}. */
        public List<String[]> getSuggestions() { return suggestions; }
    }

    public DayView dayView(long venueId, LocalDate day, SlotRequest slot) throws SQLException {
        DayView v = new DayView();
        v.busy = scheduleDao.findBusyForVenue(venueId, day.atStartOfDay(), day.plusDays(1).atStartOfDay());
        for (BusySlot b : v.busy) {
            TimelineItem t = TimelineItem.of(b.getStart(), b.getEnd(), day, b.isBlocked() ? "blocked" : "booked",
                    b.isBlocked() ? "Blocked" : "Booked");
            if (t != null) {
                v.timeline.add(t);
            }
        }
        if (slot != null && slot.isValid()) {
            v.checked = true;
            v.conflict = firstClash(v.busy, slot.getStartAt(), slot.getEndAt());
            TimelineItem req = TimelineItem.of(slot.getStartAt(), slot.getEndAt(), day,
                    v.conflict == null ? "request" : "request conflict", "Your time");
            if (req != null) {
                v.timeline.add(req);
            }
            if (v.conflict != null) {
                v.suggestions = suggest(v.busy, day, Duration.between(slot.getStart(), slot.getEnd()));
            }
        }
        return v;
    }

    /** The first busy slot that overlaps [start, end), or null when the slot is free. */
    public static BusySlot firstClash(List<BusySlot> busy, LocalDateTime start, LocalDateTime end) {
        for (BusySlot b : busy) {
            if (BusySlot.overlaps(start, end, b.getStart(), b.getEnd())) {
                return b;
            }
        }
        return null;
    }

    /** Up to three free slots of the same length on the same day, on the hour, between 08:00 and 22:00. */
    static List<String[]> suggest(List<BusySlot> busy, LocalDate day, Duration length) {
        List<String[]> out = new ArrayList<>();
        LocalDateTime now = AppClock.now();
        LocalDateTime close = day.atTime(TimelineItem.CLOSE_HOUR, 0);
        for (LocalDateTime s = day.atTime(TimelineItem.OPEN_HOUR, 0); !s.plus(length).isAfter(close) && out.size() < 3; s = s.plusHours(1)) {
            LocalDateTime e = s.plus(length);
            if (s.isAfter(now) && firstClash(busy, s, e) == null) {
                out.add(new String[] {LocalTime.from(s).toString(), LocalTime.from(e).toString()});
            }
        }
        return out;
    }
}
