package vrs.model;

import java.time.LocalDateTime;
import vrs.util.AppClock;
import vrs.util.Json;

/** A row of BLOCKED_PERIODS with its venue code and the creator's name. */
public class BlockedPeriod {

    private long id;
    private long venueId;
    private String venueCode;
    private String venueName;
    private LocalDateTime start;
    private LocalDateTime end;
    private String reason;
    private String createdBy;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getVenueId() { return venueId; }
    public void setVenueId(long venueId) { this.venueId = venueId; }
    public String getVenueCode() { return venueCode; }
    public void setVenueCode(String venueCode) { this.venueCode = venueCode; }
    public String getVenueName() { return venueName; }
    public void setVenueName(String venueName) { this.venueName = venueName; }
    public LocalDateTime getStart() { return start; }
    public void setStart(LocalDateTime start) { this.start = start; }
    public LocalDateTime getEnd() { return end; }
    public void setEnd(LocalDateTime end) { this.end = end; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    public String getStartDay() { return AppClock.day(start.toLocalDate()); }
    public String getStartTime() { return AppClock.time(start); }
    public String getEndDay() { return AppClock.day(end.toLocalDate()); }
    public String getEndTime() { return AppClock.time(end); }
    public String getSortStart() { return start.toString(); }

    /** True when the block has already ended (shown greyed out). */
    public boolean isPast() { return !end.isAfter(AppClock.now()); }

    /** e.g. "DK-A01 · Fri, 20 Nov 2026, 08:00 – 13:00" (for the delete modal). */
    public String getSummary() {
        String endPart = start.toLocalDate().equals(end.toLocalDate()) ? getEndTime() : getEndDay() + ", " + getEndTime();
        return venueCode + " · " + getStartDay() + ", " + getStartTime() + " – " + endPart;
    }

    /** Values for the Edit modal (datetime-local wants yyyy-MM-ddTHH:mm). */
    public String getEditJson() {
        return Json.object("blockedId", String.valueOf(id), "venueId", String.valueOf(venueId),
                "start", start.toString().substring(0, 16), "end", end.toString().substring(0, 16), "reason", reason);
    }

    /** Values for the Delete modal. */
    public String getDeleteJson() {
        return Json.object("blockedId", String.valueOf(id), "text:bid", "#" + id, "text:breason", reason, "text:bwhen", getSummary());
    }
}
