package vrs.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import vrs.dao.AdminDao;
import vrs.dao.ReservationDao;
import vrs.dao.ScheduleDao;
import vrs.dao.UserAdminDao;
import vrs.dao.VenueDao;
import vrs.model.BusySlot;
import vrs.model.Reservation;
import vrs.model.User;
import vrs.model.Venue;
import vrs.util.AppClock;
import vrs.util.ConnectionFactory;

/**
 * What an administrator can do to bookings (Flow 3a):
 *   - cancel an upcoming Approved booking, with a reason the applicant sees
 *   - book a venue for an applicant; when the time is taken, cancel the clashing bookings in the same step
 * Every change is one transaction that locks the venue row first (the same lock order as an applicant's
 * booking), and every action is written to RESERVATION_ACTIONS.
 */
public class AdminBookingService {

    private final ReservationDao reservationDao = new ReservationDao();
    private final VenueDao venueDao = new VenueDao();
    private final ScheduleDao scheduleDao = new ScheduleDao();
    private final UserAdminDao userDao = new UserAdminDao();
    private final AdminDao adminDao = new AdminDao();

    /** Thrown when the chosen time is already booked: lists the bookings that would have to be cancelled. */
    public static class ClashException extends BookingException {
        private static final long serialVersionUID = 1L;
        private final transient List<Reservation> clashes;

        public ClashException(String message, List<Reservation> clashes) {
            super(message);
            this.clashes = clashes;
        }

        public List<Reservation> getClashes() {
            return clashes;
        }
    }

    /** Result of a booking made by an administrator. */
    public record BookingResult(long id, List<Reservation> cancelled) { }

    /** Cancels an upcoming Approved booking. The reason is shown to the applicant in My Reservations. */
    public Reservation cancel(long adminId, long reservationId, String reason) throws BookingException, SQLException {
        String r = checkReason(reason);
        // Read the venue id first (no lock), so the locks are always taken in the same order: venue, then reservation.
        Reservation peek = adminDao.findDetail(reservationId)
                .orElseThrow(() -> new BookingException("Sorry, we could not find booking #" + reservationId + "."));
        try (Connection c = ConnectionFactory.getConnection()) {
            c.setAutoCommit(false);
            try {
                venueDao.lockById(c, peek.getVenueId());
                Reservation res = reservationDao.lockForAdmin(c, reservationId)
                        .orElseThrow(() -> new BookingException("Sorry, we could not find booking #" + reservationId + "."));
                if (!res.isAdminCancellable()) {
                    throw new BookingException(Reservation.CANCELLED.equals(res.getStatus())
                            ? "Booking #" + reservationId + " is already cancelled."
                            : !Reservation.APPROVED.equals(res.getStatus())
                                    ? "Booking #" + reservationId + " is " + res.getStatus() + " and cannot be cancelled."
                                    : "Booking #" + reservationId + " has already started, so it cannot be cancelled.");
                }
                LocalDateTime now = AppClock.now();
                reservationDao.cancel(c, reservationId, r, now);
                reservationDao.insertAction(c, reservationId, adminId, Reservation.ACTION_CANCELLED, null, now);
                c.commit();
                return res;
            } catch (BookingException | SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /**
     * Books a venue for an applicant; the booking is Approved at once.
     * If Approved bookings already use that time, nothing is saved and a {@link ClashException} lists them,
     * unless the administrator has given a reason and confirmed exactly those bookings (confirmedIds):
     * then they are cancelled (with that reason) and the new booking is saved, all in one transaction.
     * A blocked period is never overridden: the administrator must change the blocked period first.
     */
    public BookingResult bookForUser(long adminId, Long applicantId, Venue venue, SlotRequest slot, String activity,
                                     String purpose, String replaceReason, Set<Long> confirmedIds)
            throws BookingException, SQLException {
        Map<String, String> errors = new LinkedHashMap<>(slot.getErrors());
        errors.putAll(ReservationService.validateDetails(activity, purpose));
        Optional<User> applicant = applicantId == null ? Optional.empty() : userDao.findById(applicantId);
        if (applicant.isEmpty() || applicant.get().isAdmin()) {
            errors.put("applicantId", "Choose the applicant this booking is for.");
        } else if (!applicant.get().isActive()) {
            errors.put("applicantId", "This account is inactive. Choose an active applicant.");
        }
        if (!errors.isEmpty()) {
            throw new BookingException("Almost there. Please check the highlighted fields.", errors);
        }

        try (Connection c = ConnectionFactory.getConnection()) {
            c.setAutoCommit(false);
            try {
                Optional<Venue> locked = venueDao.lockById(c, venue.getId());
                if (locked.isEmpty() || !locked.get().isActive()) {
                    throw new BookingException("Sorry, this venue cannot be booked any more.");
                }
                if (slot.getAttendees() > locked.get().getCapacity()) {
                    throw new BookingException("Too many people for this venue. It holds up to "
                            + locked.get().getCapacity() + " people.");
                }
                Optional<BusySlot> block = scheduleDao.findBusyForVenue(c, venue.getId(), slot.getStartAt(), slot.getEndAt())
                        .stream().filter(BusySlot::isBlocked).findFirst();
                if (block.isPresent()) {
                    throw new BookingException("This time overlaps the blocked period \"" + block.get().getLabel() + "\" ("
                            + block.get().getTimeRange() + "). Change or delete that blocked period first.");
                }

                List<Reservation> clashes = reservationDao.lockApprovedOverlapping(c, venue.getId(), slot.getStartAt(), slot.getEndAt());
                LocalDateTime now = AppClock.now();
                if (!clashes.isEmpty()) {
                    Set<Long> ids = clashes.stream().map(Reservation::getId).collect(Collectors.toSet());
                    boolean noReason = replaceReason == null || replaceReason.isBlank();
                    if (noReason || confirmedIds == null || !ids.equals(confirmedIds)) {
                        throw new ClashException(noReason || confirmedIds == null || confirmedIds.isEmpty()
                                ? "This time is already booked. To book it anyway, give a reason: the booking"
                                        + (clashes.size() == 1 ? " below" : "s below") + " will be cancelled."
                                : "The bookings at this time changed while you were deciding. Please check the list again.",
                                clashes);
                    }
                    String r = checkReason(replaceReason);
                    for (Reservation old : clashes) {
                        reservationDao.cancel(c, old.getId(), r, now);
                        reservationDao.insertAction(c, old.getId(), adminId, Reservation.ACTION_CANCELLED, null, now);
                    }
                }
                long id = reservationDao.insertApproved(c, applicantId, venue.getId(), activity.trim(), purpose.trim(),
                        slot.getAttendees(), slot.getStartAt(), slot.getEndAt(), now);
                reservationDao.insertAction(c, id, adminId, Reservation.ACTION_BOOKED, null, now);
                c.commit();
                return new BookingResult(id, clashes);
            } catch (BookingException | SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /** A reason the applicant will read: 5 to 255 characters. */
    private static String checkReason(String reason) throws BookingException {
        String r = reason == null ? "" : reason.trim();
        if (r.length() < 5 || r.length() > 255) {
            throw new BookingException("Please give a reason the applicant will see (5 to 255 characters).");
        }
        return r;
    }
}
