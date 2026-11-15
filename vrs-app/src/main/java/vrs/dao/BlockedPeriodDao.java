package vrs.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import vrs.model.BlockedPeriod;
import vrs.util.ConnectionFactory;

/** BLOCKED_PERIODS maintenance (Flow 3c). The write methods run inside the caller's transaction. */
public class BlockedPeriodDao {

    private static final String SELECT =
            "SELECT b.blocked_id, b.venue_id, v.venue_code, v.venue_name, b.start_at, b.end_at, b.reason, u.full_name "
          + "  FROM blocked_periods b JOIN venues v ON v.venue_id = b.venue_id JOIN users u ON u.user_id = b.created_by ";

    /** Blocked periods; upcomingOnly hides the ones that have already ended. Soonest first. */
    public List<BlockedPeriod> findAll(boolean upcomingOnly, LocalDateTime now) throws SQLException {
        String sql = SELECT + (upcomingOnly ? "WHERE b.end_at > ? " : "") + "ORDER BY b.start_at, b.blocked_id";
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (upcomingOnly) {
                ps.setObject(1, now);
            }
            List<BlockedPeriod> out = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(map(rs));
                }
            }
            return out;
        }
    }

    public Optional<BlockedPeriod> findById(Connection c, long id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SELECT + "WHERE b.blocked_id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    public long insert(Connection c, long venueId, LocalDateTime start, LocalDateTime end, String reason,
                       long adminId, LocalDateTime now) throws SQLException {
        String sql = "INSERT INTO blocked_periods (venue_id, start_at, end_at, reason, created_by, created_at) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql, new String[] {"BLOCKED_ID"})) {
            ps.setLong(1, venueId);
            ps.setObject(2, start);
            ps.setObject(3, end);
            ps.setString(4, reason);
            ps.setLong(5, adminId);
            ps.setObject(6, now);
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) {
                k.next();
                return k.getLong(1);
            }
        }
    }

    public boolean update(Connection c, long id, long venueId, LocalDateTime start, LocalDateTime end, String reason) throws SQLException {
        String sql = "UPDATE blocked_periods SET venue_id = ?, start_at = ?, end_at = ?, reason = ? WHERE blocked_id = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, venueId);
            ps.setObject(2, start);
            ps.setObject(3, end);
            ps.setString(4, reason);
            ps.setLong(5, id);
            return ps.executeUpdate() == 1;
        }
    }

    /** Hard delete: blocked periods are the only rows the system really deletes. */
    public boolean delete(Connection c, long id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("DELETE FROM blocked_periods WHERE blocked_id = ?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() == 1;
        }
    }

    /** First APPROVED reservation of the venue that overlaps [start, end), as "#id activity|start|end", or empty. */
    public Optional<String[]> findApprovedOverlap(Connection c, long venueId, LocalDateTime start, LocalDateTime end) throws SQLException {
        String sql = "SELECT reservation_id, activity_name, start_at, end_at FROM reservations "
                   + "WHERE venue_id = ? AND status = 'Approved' AND start_at < ? AND end_at > ? ORDER BY start_at FETCH FIRST 1 ROWS ONLY";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, venueId);
            ps.setObject(2, end);
            ps.setObject(3, start);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(new String[] {
                        "#" + rs.getLong(1) + " " + rs.getString(2),
                        vrs.util.AppClock.day(rs.getObject(3, LocalDateTime.class).toLocalDate()),
                        vrs.util.AppClock.time(rs.getObject(3, LocalDateTime.class)) + "–"
                                + vrs.util.AppClock.time(rs.getObject(4, LocalDateTime.class))});
            }
        }
    }

    private static BlockedPeriod map(ResultSet rs) throws SQLException {
        BlockedPeriod b = new BlockedPeriod();
        b.setId(rs.getLong("blocked_id"));
        b.setVenueId(rs.getLong("venue_id"));
        b.setVenueCode(rs.getString("venue_code"));
        b.setVenueName(rs.getString("venue_name"));
        b.setStart(rs.getObject("start_at", LocalDateTime.class));
        b.setEnd(rs.getObject("end_at", LocalDateTime.class));
        b.setReason(rs.getString("reason"));
        b.setCreatedBy(rs.getString("full_name"));
        return b;
    }
}
