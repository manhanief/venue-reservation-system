package vrs.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import vrs.model.Reservation;
import vrs.util.ConnectionFactory;

/** Data access for RESERVATIONS (PreparedStatement only). */
public class ReservationDao {

    public static final int PAGE_SIZE = 10;

    /** Columns that the My Reservations table may be sorted by (whitelist: never put user text into ORDER BY). */
    private static final Map<String, String> SORTS = Map.of(
            "id", "r.reservation_id",
            "activity", "LOWER(r.activity_name)",
            "date", "r.start_at",
            "pax", "r.expected_attendees",
            "status", "r.status");

    /** What an administrator did to the row (RESERVATION_ACTIONS): old reject remarks, booked-for, cancelled-by. */
    static final String ACTION_COLUMNS =
            "(SELECT a.note FROM reservation_actions a WHERE a.reservation_id = r.reservation_id AND a.action = 'Rejected') AS remarks, "
          + "(SELECT COUNT(*) FROM reservation_actions a WHERE a.reservation_id = r.reservation_id AND a.action = 'Booked') AS admin_booked, "
          + "(SELECT COUNT(*) FROM reservation_actions a WHERE a.reservation_id = r.reservation_id AND a.action = 'Cancelled') AS admin_cancelled ";

    private static final String SELECT =
            "SELECT r.reservation_id, r.user_id, r.venue_id, v.venue_code, v.venue_name, r.activity_name, r.purpose, "
          + "       r.expected_attendees, r.start_at, r.end_at, r.status, r.cancel_reason, " + ACTION_COLUMNS
          + "  FROM reservations r "
          + "  JOIN venues v ON v.venue_id = r.venue_id ";

    /* ------------------------------------------------------------------ counts */

    public int countByUserAndStatus(long userId, String status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM reservations WHERE user_id = ? AND status = ?";
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setString(2, status);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public int countByStatus(String status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM reservations WHERE status = ?";
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /** Upcoming Approved bookings of one applicant (the "My Reservations" shortcut on the Venues page). */
    public int countUpcomingForUser(long userId, LocalDateTime now) throws SQLException {
        String sql = "SELECT COUNT(*) FROM reservations WHERE user_id = ? AND status = 'Approved' AND start_at > ?";
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setObject(2, now);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /** Count per status for one applicant, plus "All". Keys: All, Approved, Cancelled, Rejected (old history),
     *  and Pending only when old Pending rows exist. */
    public Map<String, Integer> statusCountsForUser(long userId) throws SQLException {
        Map<String, Integer> out = new LinkedHashMap<>();
        for (String s : new String[] {"All", Reservation.APPROVED, Reservation.CANCELLED, Reservation.REJECTED}) {
            out.put(s, 0);
        }
        String sql = "SELECT status, COUNT(*) FROM reservations WHERE user_id = ? GROUP BY status";
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                int all = 0;
                while (rs.next()) {
                    out.put(rs.getString(1), rs.getInt(2));
                    all += rs.getInt(2);
                }
                out.put("All", all);
            }
        }
        return out;
    }

    /* ------------------------------------------------------------------ My Reservations */

    /** Search criteria for one applicant's list. status/keyword may be null. */
    public record UserQuery(long userId, String status, String keyword, String sort, boolean asc, int page) { }

    /** Number of rows matching the query (for the pagination footer). */
    public int countForUser(UserQuery q) throws SQLException {
        List<Object> params = new ArrayList<>();
        String where = where(q, params);
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT COUNT(*) FROM reservations r JOIN venues v ON v.venue_id = r.venue_id " + where)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /** One page (10 rows) of the query, using Oracle OFFSET ... FETCH NEXT. */
    public List<Reservation> findPageForUser(UserQuery q) throws SQLException {
        List<Object> params = new ArrayList<>();
        String where = where(q, params);
        String order = SORTS.getOrDefault(q.sort(), "r.start_at") + (q.asc() ? " ASC" : " DESC");
        String sql = SELECT + where + " ORDER BY " + order + ", r.reservation_id DESC OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        params.add((q.page() - 1) * PAGE_SIZE);
        params.add(PAGE_SIZE);
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            List<Reservation> out = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(map(rs));
                }
            }
            return out;
        }
    }

    private static String where(UserQuery q, List<Object> params) {
        StringBuilder w = new StringBuilder("WHERE r.user_id = ?");
        params.add(q.userId());
        if (q.status() != null) {
            w.append(" AND r.status = ?");
            params.add(q.status());
        }
        if (q.keyword() != null && !q.keyword().isBlank()) {
            String like = "%" + VenueDao.escapeLike(q.keyword().trim().toLowerCase()) + "%";
            w.append(" AND (LOWER(r.activity_name) LIKE ? ESCAPE '\\' OR LOWER(v.venue_name) LIKE ? ESCAPE '\\'"
                   + " OR LOWER(v.venue_code) LIKE ? ESCAPE '\\')");
            params.add(like);
            params.add(like);
            params.add(like);
        }
        return w.toString();
    }

    /* ------------------------------------------------------------------ inside transactions */

    /** Inserts a new booking with status Approved (the caller has already checked the slot is free);
     *  returns the new reservation_id. */
    public long insertApproved(Connection c, long userId, long venueId, String activity, String purpose,
                               int attendees, LocalDateTime start, LocalDateTime end, LocalDateTime now) throws SQLException {
        String sql = "INSERT INTO reservations (user_id, venue_id, activity_name, purpose, expected_attendees, "
                   + "start_at, end_at, status, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, 'Approved', ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql, new String[] {"RESERVATION_ID"})) {
            ps.setLong(1, userId);
            ps.setLong(2, venueId);
            ps.setString(3, activity);
            ps.setString(4, purpose);
            ps.setInt(5, attendees);
            ps.setObject(6, start);
            ps.setObject(7, end);
            ps.setObject(8, now);
            ps.setObject(9, now);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getLong(1);
            }
        }
    }

    /** Locks one reservation that belongs to the user (FOR UPDATE). Empty if it is not theirs. */
    public Optional<Reservation> lockOwn(Connection c, long reservationId, long userId) throws SQLException {
        String sql = "SELECT r.reservation_id, r.user_id, r.venue_id, v.venue_code, v.venue_name, r.activity_name, r.purpose, "
                   + "       r.expected_attendees, r.start_at, r.end_at, r.status, r.cancel_reason, "
                   + "       NULL AS remarks, 0 AS admin_booked, 0 AS admin_cancelled "
                   + "  FROM reservations r JOIN venues v ON v.venue_id = r.venue_id "
                   + " WHERE r.reservation_id = ? AND r.user_id = ? FOR UPDATE OF r.status";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, reservationId);
            ps.setLong(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    /** Marks a reservation Cancelled with the reason (the applicant's, or the administrator's). */
    public void cancel(Connection c, long reservationId, String reason, LocalDateTime now) throws SQLException {
        String sql = "UPDATE reservations SET status = 'Cancelled', cancel_reason = ?, cancelled_at = ? WHERE reservation_id = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, reason);
            ps.setObject(2, now);
            ps.setLong(3, reservationId);
            ps.executeUpdate();
        }
    }

    /** Locks any reservation for an administrator action (FOR UPDATE). Empty if it does not exist. */
    public Optional<Reservation> lockForAdmin(Connection c, long reservationId) throws SQLException {
        String sql = "SELECT r.reservation_id, r.user_id, r.venue_id, v.venue_code, v.venue_name, r.activity_name, r.purpose, "
                   + "       r.expected_attendees, r.start_at, r.end_at, r.status, r.cancel_reason, "
                   + "       NULL AS remarks, 0 AS admin_booked, 0 AS admin_cancelled "
                   + "  FROM reservations r JOIN venues v ON v.venue_id = r.venue_id "
                   + " WHERE r.reservation_id = ? FOR UPDATE OF r.status";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, reservationId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    /** Approved bookings of a venue that overlap [from, to), locked (FOR UPDATE) so they can be cancelled
     *  in the same transaction. Includes the applicant's name for the admin "Book for a user" form. */
    public List<Reservation> lockApprovedOverlapping(Connection c, long venueId, LocalDateTime from, LocalDateTime to)
            throws SQLException {
        String sql = "SELECT r.reservation_id, r.user_id, r.venue_id, v.venue_code, v.venue_name, r.activity_name, r.purpose, "
                   + "       r.expected_attendees, r.start_at, r.end_at, r.status, r.cancel_reason, "
                   + "       NULL AS remarks, 0 AS admin_booked, 0 AS admin_cancelled, u.full_name "
                   + "  FROM reservations r JOIN venues v ON v.venue_id = r.venue_id JOIN users u ON u.user_id = r.user_id "
                   + " WHERE r.venue_id = ? AND r.status = 'Approved' AND r.start_at < ? AND r.end_at > ? "
                   + " ORDER BY r.start_at, r.reservation_id FOR UPDATE OF r.status";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, venueId);
            ps.setObject(2, to);
            ps.setObject(3, from);
            List<Reservation> out = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Reservation r = map(rs);
                    r.setApplicantName(rs.getString("full_name"));
                    out.add(r);
                }
            }
            return out;
        }
    }

    /** Records what an administrator did (RESERVATION_ACTIONS): Booked or Cancelled. */
    public void insertAction(Connection c, long reservationId, long adminId, String action, String note,
                             LocalDateTime now) throws SQLException {
        String sql = "INSERT INTO reservation_actions (reservation_id, admin_id, action, note, acted_at) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, reservationId);
            ps.setLong(2, adminId);
            ps.setString(3, action);
            ps.setString(4, note == null || note.isBlank() ? null : note.trim());
            ps.setObject(5, now);
            ps.executeUpdate();
        }
    }

    /* ------------------------------------------------------------------ helpers */

    private static void bind(PreparedStatement ps, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            ps.setObject(i + 1, params.get(i));
        }
    }

    private static Reservation map(ResultSet rs) throws SQLException {
        Reservation r = new Reservation();
        r.setId(rs.getLong("reservation_id"));
        r.setUserId(rs.getLong("user_id"));
        r.setVenueId(rs.getLong("venue_id"));
        r.setVenueCode(rs.getString("venue_code"));
        r.setVenueName(rs.getString("venue_name"));
        r.setActivityName(rs.getString("activity_name"));
        r.setPurpose(rs.getString("purpose"));
        r.setExpectedAttendees(rs.getInt("expected_attendees"));
        r.setStart(rs.getObject("start_at", LocalDateTime.class));
        r.setEnd(rs.getObject("end_at", LocalDateTime.class));
        r.setStatus(rs.getString("status"));
        r.setCancelReason(rs.getString("cancel_reason"));
        r.setAdminRemarks(rs.getString("remarks"));
        r.setBookedByAdmin(rs.getInt("admin_booked") > 0);
        r.setCancelledByAdmin(rs.getInt("admin_cancelled") > 0);
        return r;
    }
}
