package vrs.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import vrs.model.BusySlot;
import vrs.util.ConnectionFactory;

/**
 * Reads what blocks a venue: APPROVED reservations and blocked periods.
 * Cancelled (and old Pending/Rejected) reservations never block a slot.
 */
public class ScheduleDao {

    private static final String VENUE_RANGE_SQL =
              "SELECT venue_id, start_at, end_at, 'BOOKED' AS kind, 'Approved reservation' AS label, reservation_id AS ref "
            + "  FROM reservations WHERE venue_id = ? AND status = 'Approved' AND start_at < ? AND end_at > ? "
            + "UNION ALL "
            + "SELECT venue_id, start_at, end_at, 'BLOCKED' AS kind, reason AS label, blocked_id AS ref "
            + "  FROM blocked_periods WHERE venue_id = ? AND start_at < ? AND end_at > ? "
            + "ORDER BY 2";

    /** Admin version: booked slots are labelled "#1 Programming Club Talk ..." instead of "Approved reservation". */
    private static final String VENUE_RANGE_ADMIN_SQL = VENUE_RANGE_SQL.replace(
            "'Approved reservation' AS label", "'#' || reservation_id || ' ' || activity_name AS label");

    /** Busy slots of one venue that overlap [from, to) (the overlap rule). Opens its own connection. */
    public List<BusySlot> findBusyForVenue(long venueId, LocalDateTime from, LocalDateTime to) throws SQLException {
        try (Connection c = ConnectionFactory.getConnection()) {
            return findBusyForVenue(c, venueId, from, to);
        }
    }

    /** Same, with the booking's ID and activity name in the label (administrators only). */
    public List<BusySlot> findBusyForVenueDetailed(long venueId, LocalDateTime from, LocalDateTime to) throws SQLException {
        try (Connection c = ConnectionFactory.getConnection()) {
            return query(c, VENUE_RANGE_ADMIN_SQL, venueId, from, to);
        }
    }

    /** Detailed version inside the caller's transaction (approval re-check). */
    public List<BusySlot> findBusyForVenueDetailed(Connection c, long venueId, LocalDateTime from, LocalDateTime to) throws SQLException {
        return query(c, VENUE_RANGE_ADMIN_SQL, venueId, from, to);
    }

    /** Same, inside the caller's transaction (used for the re-check after the venue row is locked). */
    public List<BusySlot> findBusyForVenue(Connection c, long venueId, LocalDateTime from, LocalDateTime to) throws SQLException {
        return query(c, VENUE_RANGE_SQL, venueId, from, to);
    }

    private static List<BusySlot> query(Connection c, String sql, long venueId, LocalDateTime from, LocalDateTime to) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, venueId);
            ps.setObject(2, to);
            ps.setObject(3, from);
            ps.setLong(4, venueId);
            ps.setObject(5, to);
            ps.setObject(6, from);
            List<BusySlot> out = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(new BusySlot(
                            rs.getLong("venue_id"),
                            rs.getObject("start_at", LocalDateTime.class),
                            rs.getObject("end_at", LocalDateTime.class),
                            BusySlot.Kind.valueOf(rs.getString("kind")),
                            rs.getString("label")));
                }
            }
            return out;
        }
    }

    /** Busy slots of every venue that overlap the given day (00:00 to next day 00:00). */
    public List<BusySlot> findBusyOnDate(LocalDate date) throws SQLException {
        String sql =
              "SELECT venue_id, start_at, end_at, 'BOOKED' AS kind, 'Approved reservation' AS label "
            + "  FROM reservations WHERE status = 'Approved' AND start_at < ? AND end_at > ? "
            + "UNION ALL "
            + "SELECT venue_id, start_at, end_at, 'BLOCKED' AS kind, reason AS label "
            + "  FROM blocked_periods WHERE start_at < ? AND end_at > ? "
            + "ORDER BY 1, 2";
        LocalDateTime dayStart = date.atStartOfDay();
        LocalDateTime dayEnd = dayStart.plusDays(1);
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setObject(1, dayEnd);
            ps.setObject(2, dayStart);
            ps.setObject(3, dayEnd);
            ps.setObject(4, dayStart);
            List<BusySlot> out = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(new BusySlot(
                            rs.getLong("venue_id"),
                            rs.getObject("start_at", LocalDateTime.class),
                            rs.getObject("end_at", LocalDateTime.class),
                            BusySlot.Kind.valueOf(rs.getString("kind")),
                            rs.getString("label")));
                }
            }
            return out;
        }
    }
}
