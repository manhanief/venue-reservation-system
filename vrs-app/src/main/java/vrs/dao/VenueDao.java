package vrs.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import vrs.model.Venue;
import vrs.util.ConnectionFactory;

/** Data access for VENUES (PreparedStatement only). */
public class VenueDao {

    private static final String COLUMNS =
            "venue_id, venue_code, venue_name, location, capacity, facilities, description, is_active";

    /**
     * Active venues only, optionally filtered by a keyword (name, code, location or facilities)
     * and a minimum capacity. Sorted by venue name.
     */
    public List<Venue> searchActive(String keyword, Integer minCapacity) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT " + COLUMNS + " FROM venues WHERE is_active = 1");
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND LOWER(venue_name || ' ' || venue_code || ' ' || location || ' ' || NVL(facilities, ' '))"
                     + " LIKE ? ESCAPE '\\'");
            params.add("%" + escapeLike(keyword.trim().toLowerCase()) + "%");
        }
        if (minCapacity != null) {
            sql.append(" AND capacity >= ?");
            params.add(minCapacity);
        }
        sql.append(" ORDER BY venue_name");

        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            List<Venue> out = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(map(rs));
                }
            }
            return out;
        }
    }

    /** One venue by id, active or not (empty if it does not exist). */
    public java.util.Optional<Venue> findById(long id) throws SQLException {
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT " + COLUMNS + " FROM venues WHERE venue_id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? java.util.Optional.of(map(rs)) : java.util.Optional.empty();
            }
        }
    }

    /**
     * Locks the venue row inside the caller's transaction (SELECT ... FOR UPDATE), so two
     * requests for the same venue are checked one after the other. Empty if the venue does not exist.
     */
    public java.util.Optional<Venue> lockById(Connection c, long id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT " + COLUMNS + " FROM venues WHERE venue_id = ? FOR UPDATE")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? java.util.Optional.of(map(rs)) : java.util.Optional.empty();
            }
        }
    }

    static String escapeLike(String s) {
        return s.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    static Venue map(ResultSet rs) throws SQLException {
        Venue v = new Venue();
        v.setId(rs.getLong("venue_id"));
        v.setCode(rs.getString("venue_code"));
        v.setName(rs.getString("venue_name"));
        v.setLocation(rs.getString("location"));
        v.setCapacity(rs.getInt("capacity"));
        v.setFacilities(rs.getString("facilities"));
        v.setDescription(rs.getString("description"));
        v.setActive(rs.getInt("is_active") == 1);
        return v;
    }
}
