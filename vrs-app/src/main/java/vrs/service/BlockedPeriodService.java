package vrs.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import vrs.dao.BlockedPeriodDao;
import vrs.dao.VenueDao;
import vrs.model.Venue;
import vrs.util.AppClock;
import vrs.util.ConnectionFactory;
import vrs.util.Validator;

/** Add / edit / delete blocked periods (Flow 3c, steps 3c.3–3c.11). */
public class BlockedPeriodService {

    private final BlockedPeriodDao dao = new BlockedPeriodDao();
    private final VenueDao venueDao = new VenueDao();

    /** The raw form values. */
    public record Form(String blockedId, String venueId, String start, String end, String reason) {
        public String getBlockedId() { return blockedId; }
        public String getVenueId() { return venueId; }
        public String getStart() { return start; }
        public String getEnd() { return end; }
        public String getReason() { return reason; }
        public boolean isEdit() { return blockedId != null && !blockedId.isBlank(); }
    }

    /**
     * Validates and saves in one transaction. The venue row is locked first (the same lock the approval
     * uses), so a booking cannot be approved into the period while it is being checked and saved.
     * Rule: a blocked period must not overlap an APPROVED reservation of the same venue.
     */
    public void save(long adminId, Form f) throws BookingException, SQLException {
        Map<String, String> errors = new LinkedHashMap<>();
        Integer venueId = Validator.toInt(f.venueId());
        if (venueId == null) {
            errors.put("venueId", "Choose a venue.");
        }
        LocalDateTime start = parse(f.start());
        LocalDateTime end = parse(f.end());
        if (start == null) {
            errors.put("start", "Choose a start date and time.");
        }
        if (end == null) {
            errors.put("end", "Choose an end date and time.");
        } else if (start != null && !end.isAfter(start)) {
            errors.put("end", "End must be after the start.");
        } else if (!end.isAfter(AppClock.now())) {
            errors.put("end", "The period has already ended; choose a future time.");
        }
        String reason = f.reason() == null ? "" : f.reason().trim();
        if (reason.isEmpty() || reason.length() > 255) {
            errors.put("reason", "Reason is required (up to 255 characters).");
        }
        if (!errors.isEmpty()) {
            throw new BookingException("Not saved yet. Please check the highlighted fields.", errors);
        }

        try (Connection c = ConnectionFactory.getConnection()) {
            c.setAutoCommit(false);
            try {
                Optional<Venue> venue = venueDao.lockById(c, venueId);
                if (venue.isEmpty()) {
                    throw new BookingException("Not saved yet. Please choose a venue.", Map.of("venueId", "Choose a venue."));
                }
                Optional<String[]> clash = dao.findApprovedOverlap(c, venueId, start, end);
                if (clash.isPresent()) {
                    String[] x = clash.get();
                    String msg = "Overlaps approved reservation " + x[0].split(" ")[0] + ".";
                    throw new BookingException("Not saved yet. This time overlaps an approved reservation: " + x[0] + " uses "
                            + venue.get().getCode() + " on " + x[1] + ", " + x[2]
                            + ". Please pick another time, or cancel that booking first.", Map.of("start", msg, "end", msg));
                }
                if (f.isEdit()) {
                    Integer id = Validator.toInt(f.blockedId());
                    if (id == null || !dao.update(c, id, venueId, start, end, reason)) {
                        throw new BookingException("Sorry, we could not find this blocked period. It may have been removed.");
                    }
                } else {
                    dao.insert(c, venueId, start, end, reason, adminId, AppClock.now());
                }
                c.commit();
            } catch (BookingException | SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /** Deletes a blocked period; the time becomes bookable again. */
    public void delete(long id) throws BookingException, SQLException {
        try (Connection c = ConnectionFactory.getConnection()) {
            if (!dao.delete(c, id)) {
                throw new BookingException("Sorry, we could not find this blocked period. It may have been removed.");
            }
        }
    }

    private static LocalDateTime parse(String s) {
        if (Validator.isBlank(s)) {
            return null;
        }
        try {
            String t = s.trim();
            return LocalDateTime.parse(t.length() > 16 ? t.substring(0, 16) : t);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
