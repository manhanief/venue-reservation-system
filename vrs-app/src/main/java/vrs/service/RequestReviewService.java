package vrs.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import vrs.dao.ReservationDao;
import vrs.dao.ScheduleDao;
import vrs.dao.VenueDao;
import vrs.model.BusySlot;
import vrs.model.Reservation;
import vrs.model.Venue;
import vrs.util.AppClock;
import vrs.util.ConnectionFactory;

/** Administrator decisions on Pending requests (Flow 3a, steps 3a.4–3a.11). */
public class RequestReviewService {

    private final ReservationDao reservationDao = new ReservationDao();
    private final VenueDao venueDao = new VenueDao();
    private final ScheduleDao scheduleDao = new ScheduleDao();

    /**
     * Approves a Pending request. In ONE transaction:
     *   1. lock the venue row (SELECT ... FOR UPDATE), so no other approval/booking for this venue runs at the same time
     *   2. lock the reservation and check it is still Pending, upcoming and within capacity
     *   3. re-check the overlap with Approved reservations and blocked periods
     *   4. set status = Approved and insert the decision into RESERVATION_APPROVALS
     * Any failure rolls everything back and the request stays Pending.
     */
    public Reservation approve(long adminId, long reservationId, String remarks) throws BookingException, SQLException {
        String r = remarks == null ? "" : remarks.trim();
        if (r.length() > 255) {
            throw new BookingException("Remarks can be up to 255 characters.");
        }
        // Read the venue id first (no lock), so the locks below are always taken in the same order:
        // venue row, then reservation row. The same order as submit, which avoids deadlocks.
        Reservation peek = new vrs.dao.AdminDao().findDetail(reservationId)
                .orElseThrow(() -> new BookingException("Request #" + reservationId + " was not found."));
        try (Connection c = ConnectionFactory.getConnection()) {
            c.setAutoCommit(false);
            try {
                Venue venue = venueDao.lockById(c, peek.getVenueId())
                        .orElseThrow(() -> new BookingException("The venue of request #" + reservationId + " no longer exists."));
                Reservation res = reservationDao.lockForDecision(c, reservationId)
                        .orElseThrow(() -> new BookingException("Request #" + reservationId + " was not found."));

                checkStillPending(res);
                if (!venue.isActive()) {
                    throw new BookingException("Request #" + reservationId + " cannot be approved because venue " + venue.getCode() + " is inactive.");
                }
                if (!res.getStart().isAfter(AppClock.now())) {
                    throw new BookingException("Request #" + reservationId + " cannot be approved because its start time has already passed.");
                }
                if (res.getExpectedAttendees() > venue.getCapacity()) {
                    throw new BookingException("Request #" + reservationId + " cannot be approved. " + res.getExpectedAttendees()
                            + " people is more than " + venue.getCode() + " holds (" + venue.getCapacity() + ").");
                }
                List<BusySlot> clash = scheduleDao.findBusyForVenueDetailed(c, res.getVenueId(), res.getStart(), res.getEnd());
                if (!clash.isEmpty()) {
                    BusySlot b = clash.get(0);
                    throw new BookingException("Request #" + reservationId + " cannot be approved. It overlaps "
                            + (b.isBlocked() ? "blocked period \"" + b.getLabel() + "\"" : "approved reservation " + b.getLabel())
                            + " (" + b.getTimeRange() + "), so it stays Pending.");
                }
                LocalDateTime now = AppClock.now();
                reservationDao.updateStatus(c, reservationId, Reservation.APPROVED);
                reservationDao.insertApproval(c, reservationId, adminId, Reservation.APPROVED, r, now);
                c.commit();
                return res;
            } catch (BookingException | SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /** Rejects a Pending request; remarks are required (shown to the applicant). */
    public Reservation reject(long adminId, long reservationId, String remarks) throws BookingException, SQLException {
        String r = remarks == null ? "" : remarks.trim();
        if (r.length() < 5 || r.length() > 255) {
            throw new BookingException("Please add a short remark so the applicant knows why (5 to 255 characters).");
        }
        try (Connection c = ConnectionFactory.getConnection()) {
            c.setAutoCommit(false);
            try {
                Reservation res = reservationDao.lockForDecision(c, reservationId)
                        .orElseThrow(() -> new BookingException("Request #" + reservationId + " was not found."));
                checkStillPending(res);
                reservationDao.updateStatus(c, reservationId, Reservation.REJECTED);
                reservationDao.insertApproval(c, reservationId, adminId, Reservation.REJECTED, r, AppClock.now());
                c.commit();
                return res;
            } catch (BookingException | SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    private static void checkStillPending(Reservation res) throws BookingException {
        if (!Reservation.PENDING.equals(res.getStatus())) {
            throw new BookingException("Request #" + res.getId() + " is already " + res.getStatus()
                    + ". Someone else may have cancelled or decided it just now.");
        }
    }
}
