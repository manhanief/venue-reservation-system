package vrs.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import vrs.model.Reservation;
import vrs.util.ConnectionFactory;

/** Read-only queries for the administrator screens (dashboard and pending requests). */
public class AdminDao {

    /** 1 when the reservation overlaps an Approved reservation or a blocked period of its venue. */
    private static final String CONFLICT_FLAG =
            "CASE WHEN EXISTS (SELECT 1 FROM reservations x WHERE x.venue_id = r.venue_id AND x.status = 'Approved' "
          + "                   AND x.reservation_id <> r.reservation_id AND x.start_at < r.end_at AND x.end_at > r.start_at) "
          + "       OR EXISTS (SELECT 1 FROM blocked_periods b WHERE b.venue_id = r.venue_id "
          + "                   AND b.start_at < r.end_at AND b.end_at > r.start_at) THEN 1 ELSE 0 END AS has_conflict";

    private static final String SELECT_DETAIL =
            "SELECT r.reservation_id, r.user_id, r.venue_id, r.activity_name, r.purpose, r.expected_attendees, "
          + "       r.start_at, r.end_at, r.status, r.created_at, u.full_name, u.email, "
          + "       v.venue_code, v.venue_name, v.location, v.capacity, v.is_active, " + CONFLICT_FLAG + " "
          + "  FROM reservations r JOIN users u ON u.user_id = r.user_id JOIN venues v ON v.venue_id = r.venue_id ";

    /** Pending requests, oldest first (first come, first served), optionally filtered by a keyword. */
    public List<Reservation> findPending(String keyword) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT_DETAIL + "WHERE r.status = 'Pending'");
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.isBlank()) {
            String like = "%" + VenueDao.escapeLike(keyword.trim().toLowerCase()) + "%";
            sql.append(" AND (LOWER(r.activity_name) LIKE ? ESCAPE '\\' OR LOWER(u.full_name) LIKE ? ESCAPE '\\'"
                     + " OR LOWER(v.venue_code) LIKE ? ESCAPE '\\')");
            params.add(like);
            params.add(like);
            params.add(like);
        }
        sql.append(" ORDER BY r.created_at, r.reservation_id");
        return list(sql.toString(), params);
    }

    /** The newest Pending requests, for the dashboard. */
    public List<Reservation> findLatestPending(int limit) throws SQLException {
        return list(SELECT_DETAIL + "WHERE r.status = 'Pending' ORDER BY r.created_at DESC FETCH FIRST ? ROWS ONLY", List.of(limit));
    }

    /** One reservation with applicant and venue details (any status). */
    public Optional<Reservation> findDetail(long id) throws SQLException {
        List<Reservation> l = list(SELECT_DETAIL + "WHERE r.reservation_id = ?", List.of(id));
        return l.isEmpty() ? Optional.empty() : Optional.of(l.get(0));
    }

    /** Approved reservations that start in [from, to), for "Approved bookings this week". */
    public List<Reservation> findApprovedBetween(LocalDateTime from, LocalDateTime to) throws SQLException {
        return list(SELECT_DETAIL + "WHERE r.status = 'Approved' AND r.start_at >= ? AND r.start_at < ? ORDER BY r.start_at",
                List.of(from, to));
    }

    /* ------------------------------------------------------------------ dashboard numbers */

    /** {count, total hours} of Approved reservations starting in [from, to). */
    public double[] approvedCountAndHours(LocalDateTime from, LocalDateTime to) throws SQLException {
        String sql = "SELECT COUNT(*), NVL(SUM((CAST(end_at AS DATE) - CAST(start_at AS DATE)) * 24), 0) "
                   + "FROM reservations WHERE status = 'Approved' AND start_at >= ? AND start_at < ?";
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setObject(1, from);
            ps.setObject(2, to);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return new double[] {rs.getInt(1), rs.getDouble(2)};
            }
        }
    }

    /** {active, total} venues. */
    public int[] venueCounts() throws SQLException {
        String sql = "SELECT NVL(SUM(is_active), 0), COUNT(*) FROM venues";
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return new int[] {rs.getInt(1), rs.getInt(2)};
        }
    }

    /** Codes of inactive venues, e.g. ["OC-01"]. */
    public List<String> inactiveVenueCodes() throws SQLException {
        List<String> out = new ArrayList<>();
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT venue_code FROM venues WHERE is_active = 0 ORDER BY venue_code");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                out.add(rs.getString(1));
            }
        }
        return out;
    }

    /** A blocked period row for the dashboard list. */
    public record BlockedRow(long id, String venueCode, LocalDateTime start, LocalDateTime end, String reason) {
        public String getVenueCode() { return venueCode; }
        public String getReason() { return reason; }
        public int getDayOfMonth() { return start.getDayOfMonth(); }
        public String getMonth() {
            return start.getMonth().getDisplayName(java.time.format.TextStyle.SHORT, java.util.Locale.ENGLISH);
        }
        public String getStartLabel() { return vrs.util.AppClock.day(start.toLocalDate()) + ", " + vrs.util.AppClock.time(start); }
        public String getTimeRange() {
            return new vrs.model.BusySlot(0, start, end, vrs.model.BusySlot.Kind.BLOCKED, reason).getTimeRange();
        }
    }

    /** Blocked periods that have not ended yet, soonest first. */
    public List<BlockedRow> findUpcomingBlocked(LocalDateTime now, int limit) throws SQLException {
        String sql = "SELECT b.blocked_id, v.venue_code, b.start_at, b.end_at, b.reason FROM blocked_periods b "
                   + "JOIN venues v ON v.venue_id = b.venue_id WHERE b.end_at > ? ORDER BY b.start_at FETCH FIRST ? ROWS ONLY";
        List<BlockedRow> out = new ArrayList<>();
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setObject(1, now);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(new BlockedRow(rs.getLong(1), rs.getString(2), rs.getObject(3, LocalDateTime.class),
                            rs.getObject(4, LocalDateTime.class), rs.getString(5)));
                }
            }
        }
        return out;
    }

    public int countUpcomingBlocked(LocalDateTime now) throws SQLException {
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM blocked_periods WHERE end_at > ?")) {
            ps.setObject(1, now);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /* ------------------------------------------------------------------ helpers */

    private static List<Reservation> list(String sql, List<Object> params) throws SQLException {
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            List<Reservation> out = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(map(rs));
                }
            }
            return out;
        }
    }

    private static Reservation map(ResultSet rs) throws SQLException {
        Reservation r = new Reservation();
        r.setId(rs.getLong("reservation_id"));
        r.setUserId(rs.getLong("user_id"));
        r.setVenueId(rs.getLong("venue_id"));
        r.setActivityName(rs.getString("activity_name"));
        r.setPurpose(rs.getString("purpose"));
        r.setExpectedAttendees(rs.getInt("expected_attendees"));
        r.setStart(rs.getObject("start_at", LocalDateTime.class));
        r.setEnd(rs.getObject("end_at", LocalDateTime.class));
        r.setStatus(rs.getString("status"));
        r.setCreatedAt(rs.getObject("created_at", LocalDateTime.class));
        r.setApplicantName(rs.getString("full_name"));
        r.setApplicantEmail(rs.getString("email"));
        r.setVenueCode(rs.getString("venue_code"));
        r.setVenueName(rs.getString("venue_name"));
        r.setVenueLocation(rs.getString("location"));
        r.setVenueCapacity(rs.getInt("capacity"));
        r.setVenueActive(rs.getInt("is_active") == 1);
        r.setConflict(rs.getInt("has_conflict") == 1);
        return r;
    }
}
