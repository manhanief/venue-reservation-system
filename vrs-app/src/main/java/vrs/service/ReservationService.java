package vrs.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import vrs.dao.ReservationDao;
import vrs.dao.ScheduleDao;
import vrs.dao.VenueDao;
import vrs.model.BusySlot;
import vrs.model.Reservation;
import vrs.model.Venue;
import vrs.util.AppClock;
import vrs.util.ConnectionFactory;

/** Booking and cancelling by the applicant (Flow 2, steps 2.20–2.25 and 2.29–2.36). */
public class ReservationService {

    private final VenueDao venueDao = new VenueDao();
    private final ScheduleDao scheduleDao = new ScheduleDao();
    private final ReservationDao reservationDao = new ReservationDao();

    /** Server-side rules for the details step. Returns field -> message; empty when valid. */
    public static Map<String, String> validateDetails(String activity, String purpose) {
        Map<String, String> errors = new LinkedHashMap<>();
        int a = activity == null ? 0 : activity.trim().length();
        int p = purpose == null ? 0 : purpose.trim().length();
        int letters = letterCount(purpose);
        if (a < 5 || a > 150) {
            errors.put("activityName", a == 0 ? "Activity name is required."
                    : "Activity name must be 5 to 150 characters (you entered " + a + ").");
        }
        if (p == 0) {
            errors.put("purpose", "Purpose is required.");
        } else if (letters < MIN_PURPOSE_LETTERS) {
            errors.put("purpose", "Purpose needs at least " + MIN_PURPOSE_LETTERS + " letters (you entered " + letters + ").");
        } else if (p > 500) {
            errors.put("purpose", "Purpose can be up to 500 characters (you entered " + p + ").");
        }
        return errors;
    }

    /** Purpose must have at least this many letters, e.g. "Club meeting". */
    public static final int MIN_PURPOSE_LETTERS = 3;

    /** Number of letters (A-Z, also accented letters); spaces, digits and symbols do not count. */
    public static int letterCount(String text) {
        return text == null ? 0 : (int) text.codePoints().filter(Character::isLetter).count();
    }

    /**
     * Books the slot: the reservation is saved as Approved at once (no administrator review).
     * Everything is checked again on the server, inside one transaction that first locks the
     * venue row, so two people can never get the same slot.
     *
     * @return the new reservation_id
     * @throws BookingException when a rule fails (message is shown to the user)
     * @throws SQLException     on a database error (the transaction is rolled back)
     */
    public long submit(long userId, long venueId, SlotRequest slot, String activity, String purpose)
            throws BookingException, SQLException {
        Map<String, String> errors = new LinkedHashMap<>(slot.getErrors());
        errors.putAll(validateDetails(activity, purpose));
        if (!errors.isEmpty()) {
            throw new BookingException("Almost there. Please check the highlighted fields.", errors);
        }

        try (Connection c = ConnectionFactory.getConnection()) {
            c.setAutoCommit(false);
            try {
                Optional<Venue> venue = venueDao.lockById(c, venueId);
                if (venue.isEmpty() || !venue.get().isActive()) {
                    throw new BookingException("Sorry, this venue cannot be booked any more.");
                }
                if (slot.getAttendees() > venue.get().getCapacity()) {
                    throw new BookingException("Too many people for this venue. It holds up to "
                            + venue.get().getCapacity() + " people.");
                }
                List<BusySlot> busy = scheduleDao.findBusyForVenue(c, venueId, slot.getStartAt(), slot.getEndAt());
                if (!busy.isEmpty()) {
                    BusySlot b = busy.get(0);
                    throw new BookingException("Sorry, this time was just taken. It overlaps "
                            + (b.isBlocked() ? "a blocked period (" + b.getLabel() + ")" : "an approved booking")
                            + ", " + b.getTimeRange() + ". Please choose another time.");
                }
                LocalDateTime now = AppClock.now();
                long id = reservationDao.insertApproved(c, userId, venueId, activity.trim(), purpose.trim(),
                        slot.getAttendees(), slot.getStartAt(), slot.getEndAt(), now);
                c.commit();
                return id;
            } catch (BookingException | SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /**
     * Cancels the applicant's own upcoming Approved reservation with a reason.
     * The row is locked first, so the applicant and an administrator cannot cancel it at the same moment.
     */
    public Reservation cancel(long userId, long reservationId, String reason) throws BookingException, SQLException {
        String r = reason == null ? "" : reason.trim();
        if (r.length() < 5 || r.length() > 255) {
            throw new BookingException("Please tell us why you are cancelling (5 to 255 characters).");
        }
        try (Connection c = ConnectionFactory.getConnection()) {
            c.setAutoCommit(false);
            try {
                Reservation res = reservationDao.lockOwn(c, reservationId, userId)
                        .orElseThrow(() -> new BookingException("Sorry, we could not find this reservation."));
                if (!res.isCancellable()) {
                    throw new BookingException("Reservation #" + reservationId
                            + " cannot be cancelled. You can only cancel upcoming reservations that are Approved.");
                }
                reservationDao.cancel(c, reservationId, r, AppClock.now());
                c.commit();
                return res;
            } catch (BookingException | SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }
}
