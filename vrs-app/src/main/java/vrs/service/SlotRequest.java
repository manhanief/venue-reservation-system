package vrs.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.Map;
import vrs.model.TimelineItem;
import vrs.util.AppClock;
import vrs.util.Validator;

/**
 * The slot an applicant asks for: date, start, end, expected attendees.
 * Built from request parameters and validated on the server (Flow 2, step 2.11).
 * The raw text is kept so the form can be shown again exactly as typed.
 */
public class SlotRequest {

    private final String dateText;
    private final String startText;
    private final String endText;
    private final String attendeesText;
    private LocalDate date;
    private LocalTime start;
    private LocalTime end;
    private Integer attendees;
    private final Map<String, String> errors = new LinkedHashMap<>();

    private SlotRequest(String date, String start, String end, String attendees) {
        this.dateText = Validator.clean(date, 10);
        this.startText = Validator.clean(start, 5);
        this.endText = Validator.clean(end, 5);
        this.attendeesText = Validator.clean(attendees, 6);
    }

    /** True when the user has filled in a start or end time, i.e. asked for a check. */
    public boolean isSubmitted() {
        return !startText.isEmpty() || !endText.isEmpty() || !attendeesText.isEmpty();
    }

    /** Parses and validates against the venue capacity and the current time. */
    public static SlotRequest of(String date, String start, String end, String attendees, int capacity) {
        SlotRequest s = new SlotRequest(date, start, end, attendees);
        LocalDateTime now = AppClock.now();

        s.date = Validator.toDate(s.dateText);
        if (s.date == null) {
            s.errors.put("date", "Choose a date.");
        } else if (s.date.isBefore(now.toLocalDate())) {
            s.errors.put("date", "Choose today or a future date.");
        }

        s.start = Validator.toTime(s.startText);
        s.end = Validator.toTime(s.endText);
        if (s.start == null) {
            s.errors.put("start", "Start time is required.");
        }
        if (s.end == null) {
            s.errors.put("end", "End time is required.");
        }
        if (s.start != null && s.end != null) {
            if (!s.end.isAfter(s.start)) {
                s.errors.put("end", "End time must be after the start time.");
            } else if (s.start.isBefore(LocalTime.of(TimelineItem.OPEN_HOUR, 0))
                    || s.end.isAfter(LocalTime.of(TimelineItem.CLOSE_HOUR, 0))) {
                s.errors.put("start", "Bookings must be between 08:00 and 22:00.");
            } else if (s.date != null && !s.date.atTime(s.start).isAfter(now)) {
                s.errors.put("start", "Start time must be in the future.");
            }
        }

        s.attendees = Validator.toInt(s.attendeesText);
        if (s.attendees == null || s.attendees < 1 || s.attendees > capacity) {
            s.errors.put("attendees", "Expected attendees must be between 1 and the venue capacity (" + capacity + ").");
        }
        return s;
    }

    public boolean isValid() { return errors.isEmpty(); }
    public Map<String, String> getErrors() { return errors; }

    public LocalDate getDate() { return date; }
    public LocalTime getStart() { return start; }
    public LocalTime getEnd() { return end; }
    public Integer getAttendees() { return attendees; }
    public LocalDateTime getStartAt() { return date.atTime(start); }
    public LocalDateTime getEndAt() { return date.atTime(end); }

    public String getDateText() { return dateText; }
    public String getStartText() { return startText; }
    public String getEndText() { return endText; }
    public String getAttendeesText() { return attendeesText; }

    /** e.g. "Fri, 20 Nov 2026" */
    public String getDateLabel() { return date == null ? "" : AppClock.day(date); }
    /** e.g. "17:00–20:00" */
    public String getTimeLabel() { return start + "–" + end; }

    /** Length in hours, e.g. "3" or "1.5". */
    public String getHoursLabel() {
        double h = java.time.Duration.between(start, end).toMinutes() / 60.0;
        return h == Math.floor(h) ? String.valueOf((long) h) : String.valueOf(h);
    }
}
