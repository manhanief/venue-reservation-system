package vrs.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import vrs.model.Reservation;
import vrs.util.ConnectionFactory;

/** The reservation report (Flow 3d): filters, summary, sorted and paged rows. */
public class ReportDao {

    public static final int PAGE_SIZE = 10;

    /** Sortable columns (whitelist; user text never goes into ORDER BY). */
    private static final Map<String, String> SORTS = Map.of(
            "id", "r.reservation_id",
            "date", "r.start_at",
            "venue", "v.venue_code",
            "activity", "LOWER(r.activity_name)",
            "applicant", "LOWER(u.full_name)",
            "pax", "r.expected_attendees",
            "hours", "(CAST(r.end_at AS DATE) - CAST(r.start_at AS DATE))",
            "status", "r.status");

    /** Report filters. venueId/status/keyword may be null; from/to are whole days (inclusive). */
    public record Filter(Long venueId, String status, LocalDate from, LocalDate to, String keyword) { }

    /** {total, approved, approved hours}. */
    public double[] summary(Filter f) throws SQLException {
        List<Object> p = new ArrayList<>();
        String where = where(f, p);
        String sql = "SELECT COUNT(*), "
                   + "SUM(CASE WHEN r.status = 'Approved' THEN 1 ELSE 0 END), "
                   + "NVL(SUM(CASE WHEN r.status = 'Approved' THEN (CAST(r.end_at AS DATE) - CAST(r.start_at AS DATE)) * 24 END), 0) "
                   + FROM + where;
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, p);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return new double[] {rs.getInt(1), rs.getInt(2), rs.getDouble(3)};
            }
        }
    }

    /** One page of rows; page = 0 means all rows (print view). */
    public List<Reservation> rows(Filter f, String sort, boolean asc, int page) throws SQLException {
        List<Object> p = new ArrayList<>();
        String sql = "SELECT r.reservation_id, r.user_id, r.venue_id, r.activity_name, r.purpose, r.expected_attendees, "
                   + "r.start_at, r.end_at, r.status, r.created_at, u.full_name, u.email, v.venue_code, v.venue_name, "
                   + "v.location, v.capacity, v.is_active " + FROM + where(f, p)
                   + " ORDER BY " + SORTS.getOrDefault(sort, "r.start_at") + (asc ? " ASC" : " DESC") + ", r.reservation_id";
        if (page > 0) {
            sql += " OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
            p.add((page - 1) * PAGE_SIZE);
            p.add(PAGE_SIZE);
        }
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, p);
            List<Reservation> out = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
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
                    out.add(r);
                }
            }
            return out;
        }
    }

    private static final String FROM =
            " FROM reservations r JOIN users u ON u.user_id = r.user_id JOIN venues v ON v.venue_id = r.venue_id ";

    private static String where(Filter f, List<Object> p) {
        StringBuilder w = new StringBuilder("WHERE r.start_at >= ? AND r.start_at < ?");
        p.add(f.from().atStartOfDay());
        p.add(f.to().plusDays(1).atStartOfDay());
        if (f.venueId() != null) {
            w.append(" AND r.venue_id = ?");
            p.add(f.venueId());
        }
        if (f.status() != null) {
            w.append(" AND r.status = ?");
            p.add(f.status());
        }
        if (f.keyword() != null && !f.keyword().isBlank()) {
            String like = "%" + VenueDao.escapeLike(f.keyword().trim().toLowerCase()) + "%";
            w.append(" AND (LOWER(r.activity_name) LIKE ? ESCAPE '\\' OR LOWER(u.full_name) LIKE ? ESCAPE '\\')");
            p.add(like);
            p.add(like);
        }
        return w.toString();
    }

    private static void bind(PreparedStatement ps, List<Object> p) throws SQLException {
        for (int i = 0; i < p.size(); i++) {
            ps.setObject(i + 1, p.get(i));
        }
    }
}
