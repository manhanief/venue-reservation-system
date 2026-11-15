package vrs.model;

import java.time.LocalDateTime;
import vrs.util.AppClock;

/** A row of RESERVATIONS joined with its venue and (optional) admin decision remarks. */
public class Reservation {

    public static final String PENDING = "Pending";
    public static final String APPROVED = "Approved";
    public static final String REJECTED = "Rejected";
    public static final String CANCELLED = "Cancelled";

    private long id;
    private long userId;
    private long venueId;
    private String venueCode;
    private String venueName;
    private String activityName;
    private String purpose;
    private int expectedAttendees;
    private LocalDateTime start;
    private LocalDateTime end;
    private String status;
    private String cancelReason;
    private String adminRemarks;

    /* Filled by the admin queries */
    private String applicantName;
    private String applicantEmail;
    private String venueLocation;
    private int venueCapacity;
    private boolean venueActive = true;
    private LocalDateTime createdAt;
    private boolean conflict;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }
    public long getVenueId() { return venueId; }
    public void setVenueId(long venueId) { this.venueId = venueId; }
    public String getVenueCode() { return venueCode; }
    public void setVenueCode(String venueCode) { this.venueCode = venueCode; }
    public String getVenueName() { return venueName; }
    public void setVenueName(String venueName) { this.venueName = venueName; }
    public String getActivityName() { return activityName; }
    public void setActivityName(String activityName) { this.activityName = activityName; }
    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }
    public int getExpectedAttendees() { return expectedAttendees; }
    public void setExpectedAttendees(int expectedAttendees) { this.expectedAttendees = expectedAttendees; }
    public LocalDateTime getStart() { return start; }
    public void setStart(LocalDateTime start) { this.start = start; }
    public LocalDateTime getEnd() { return end; }
    public void setEnd(LocalDateTime end) { this.end = end; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getCancelReason() { return cancelReason; }
    public void setCancelReason(String cancelReason) { this.cancelReason = cancelReason; }
    public String getAdminRemarks() { return adminRemarks; }
    public void setAdminRemarks(String adminRemarks) { this.adminRemarks = adminRemarks; }

    public String getApplicantName() { return applicantName; }
    public void setApplicantName(String applicantName) { this.applicantName = applicantName; }
    public String getApplicantEmail() { return applicantEmail; }
    public void setApplicantEmail(String applicantEmail) { this.applicantEmail = applicantEmail; }
    public String getVenueLocation() { return venueLocation; }
    public void setVenueLocation(String venueLocation) { this.venueLocation = venueLocation; }
    public int getVenueCapacity() { return venueCapacity; }
    public void setVenueCapacity(int venueCapacity) { this.venueCapacity = venueCapacity; }
    public boolean isVenueActive() { return venueActive; }
    public void setVenueActive(boolean venueActive) { this.venueActive = venueActive; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    /** True when the request overlaps an Approved reservation or a blocked period (admin lists). */
    public boolean isConflict() { return conflict; }
    public void setConflict(boolean conflict) { this.conflict = conflict; }

    /* ---------- display helpers used by the JSPs ---------- */

    /** e.g. "Fri, 13 Nov 2026, 11:45" */
    public String getSubmittedLabel() {
        return createdAt == null ? "" : AppClock.day(createdAt.toLocalDate()) + ", " + AppClock.time(createdAt);
    }

    /** e.g. "13 Nov, 11:45" */
    public String getSubmittedShort() {
        return createdAt == null ? "" : createdAt.getDayOfMonth() + " "
                + createdAt.getMonth().getDisplayName(java.time.format.TextStyle.SHORT, java.util.Locale.ENGLISH)
                + ", " + AppClock.time(createdAt);
    }

    /** Month of the start date, e.g. "Nov" (for the date tiles). */
    public String getMonthShort() {
        return start.getMonth().getDisplayName(java.time.format.TextStyle.SHORT, java.util.Locale.ENGLISH);
    }

    /** Length in hours, e.g. "3" or "1.5". */
    public String getHours() {
        double h = java.time.Duration.between(start, end).toMinutes() / 60.0;
        return h == Math.floor(h) ? String.valueOf((long) h) : String.valueOf(h);
    }

    /** Attendees as a percentage of capacity (0-100), for the capacity bar. */
    public int getCapacityPct() {
        return venueCapacity <= 0 ? 0 : Math.min(100, Math.round(expectedAttendees * 100f / venueCapacity));
    }

    public String getDayLabel() { return AppClock.day(start.toLocalDate()); }
    public String getTimeRange() { return AppClock.time(start) + " – " + AppClock.time(end); }
    public String getSortDate() { return start.toString(); }
    /** CSS class suffix, e.g. "pending" for status-pending. */
    public String getStatusCss() { return status.toLowerCase(); }

    public String getStatusIcon() {
        switch (status) {
            case PENDING: return "bi-hourglass-split";
            case APPROVED: return "bi-check-circle";
            case REJECTED: return "bi-x-circle";
            default: return "bi-slash-circle";
        }
    }

    /** Cancel rule (Flow 2, step 2.29): upcoming AND Pending or Approved. Ownership is checked by the query. */
    public boolean isCancellable() {
        return (PENDING.equals(status) || APPROVED.equals(status)) && start.isAfter(AppClock.now());
    }

    /** Short reason shown under a disabled Cancel button. */
    public String getCancelBlockReason() {
        if (CANCELLED.equals(status)) return "Already cancelled";
        if (REJECTED.equals(status)) return "Rejected";
        if (!start.isAfter(AppClock.now())) return "Already past";
        return "";
    }
}
