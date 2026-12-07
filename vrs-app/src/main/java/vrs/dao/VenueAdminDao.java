package vrs.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import vrs.model.Venue;
import vrs.util.ConnectionFactory;

/** Venue maintenance for administrators (Flow 3b). Venues are never deleted, only deactivated. */
public class VenueAdminDao {

    private static final Map<String, String> SORTS = Map.of(
            "code", "v.venue_code", "name", "LOWER(v.venue_name)", "capacity", "v.capacity", "status", "v.is_active");

    /** All venues (active and inactive) with the number of upcoming Approved bookings of each. */
    public List<Venue> findAll(String keyword, String sort, boolean asc, LocalDateTime now) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT v.venue_id, v.venue_code, v.venue_name, v.location, v.capacity, v.facilities, v.description, v.is_active, "
              + "       (SELECT COUNT(*) FROM reservations r WHERE r.venue_id = v.venue_id AND r.status = 'Approved' AND r.start_at > ?) AS upcoming_bookings "
              + "  FROM venues v");
        List<Object> params = new ArrayList<>();
        params.add(now);
        if (keyword != null && !keyword.isBlank()) {
            String like = "%" + VenueDao.escapeLike(keyword.trim().toLowerCase()) + "%";
            sql.append(" WHERE LOWER(v.venue_code || ' ' || v.venue_name || ' ' || v.location) LIKE ? ESCAPE '\\'");
            params.add(like);
        }
        sql.append(" ORDER BY ").append(SORTS.getOrDefault(sort, "v.venue_code")).append(asc ? " ASC" : " DESC")
           .append(", v.venue_code");
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            List<Venue> out = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Venue v = VenueDao.map(rs);
                    v.setUpcomingBookings(rs.getInt("upcoming_bookings"));
                    out.add(v);
                }
            }
            return out;
        }
    }

    /** True when another venue already uses this code (case-insensitive). */
    public boolean codeTaken(String code, Long exceptVenueId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM venues WHERE UPPER(venue_code) = UPPER(?) AND venue_id <> ?";
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, code);
            ps.setLong(2, exceptVenueId == null ? -1 : exceptVenueId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    /** Inserts a venue and returns its new venue_id. */
    public long insert(Venue v) throws SQLException {
        String sql = "INSERT INTO venues (venue_code, venue_name, location, capacity, facilities, description, is_active) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, new String[] {"VENUE_ID"})) {
            bind(ps, v);
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) {
                k.next();
                return k.getLong(1);
            }
        }
    }

    /** Updates every editable field of a venue; returns false if it does not exist. */
    public boolean update(Venue v) throws SQLException {
        String sql = "UPDATE venues SET venue_code = ?, venue_name = ?, location = ?, capacity = ?, facilities = ?, "
                   + "description = ?, is_active = ? WHERE venue_id = ?";
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, v);
            ps.setLong(8, v.getId());
            return ps.executeUpdate() == 1;
        }
    }

    /** Soft delete (active = false) or reactivate. */
    public boolean setActive(long venueId, boolean active) throws SQLException {
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE venues SET is_active = ? WHERE venue_id = ?")) {
            ps.setInt(1, active ? 1 : 0);
            ps.setLong(2, venueId);
            return ps.executeUpdate() == 1;
        }
    }

    private static void bind(PreparedStatement ps, Venue v) throws SQLException {
        ps.setString(1, v.getCode());
        ps.setString(2, v.getName());
        ps.setString(3, v.getLocation());
        ps.setInt(4, v.getCapacity());
        ps.setString(5, v.getFacilities());
        ps.setString(6, v.getDescription());
        ps.setInt(7, v.isActive() ? 1 : 0);
    }
}
