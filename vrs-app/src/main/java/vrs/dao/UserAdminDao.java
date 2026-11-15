package vrs.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import vrs.model.User;
import vrs.util.ConnectionFactory;

/** Account maintenance for administrators. Users are never deleted, only deactivated. */
public class UserAdminDao {

    private static final Map<String, String> SORTS = Map.of(
            "name", "LOWER(u.full_name)", "email", "LOWER(u.email)", "role", "r.role_name",
            "status", "u.account_status", "created", "u.created_at");

    private static final String SELECT =
            "SELECT u.user_id, r.role_name, u.full_name, u.email, u.phone, u.password_hash, u.account_status, u.created_at "
          + "  FROM users u JOIN roles r ON r.role_id = u.role_id ";

    /** All accounts, optionally filtered by keyword (name/email) and role name. */
    public List<User> findAll(String keyword, String role, String sort, boolean asc) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT + "WHERE 1 = 1");
        List<Object> p = new ArrayList<>();
        if (keyword != null && !keyword.isBlank()) {
            String like = "%" + VenueDao.escapeLike(keyword.trim().toLowerCase()) + "%";
            sql.append(" AND (LOWER(u.full_name) LIKE ? ESCAPE '\\' OR LOWER(u.email) LIKE ? ESCAPE '\\')");
            p.add(like);
            p.add(like);
        }
        if (role != null) {
            sql.append(" AND r.role_name = ?");
            p.add(role);
        }
        sql.append(" ORDER BY ").append(SORTS.getOrDefault(sort, "LOWER(u.full_name)")).append(asc ? " ASC" : " DESC")
           .append(", u.user_id");
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < p.size(); i++) {
                ps.setObject(i + 1, p.get(i));
            }
            List<User> out = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(map(rs));
                }
            }
            return out;
        }
    }

    public Optional<User> findById(long id) throws SQLException {
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT + "WHERE u.user_id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    /** True when another account already uses this email (case-insensitive). */
    public boolean emailTaken(String email, Long exceptUserId) throws SQLException {
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT COUNT(*) FROM users WHERE LOWER(email) = LOWER(?) AND user_id <> ?")) {
            ps.setString(1, email);
            ps.setLong(2, exceptUserId == null ? -1 : exceptUserId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    /** Inserts an account; the role is given by name. Returns the new user_id. */
    public long insert(User u, String passwordHash, LocalDateTime now) throws SQLException {
        String sql = "INSERT INTO users (role_id, full_name, email, phone, password_hash, account_status, created_at, updated_at) "
                   + "VALUES ((SELECT role_id FROM roles WHERE role_name = ?), ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, new String[] {"USER_ID"})) {
            ps.setString(1, u.getRoleName());
            ps.setString(2, u.getFullName());
            ps.setString(3, u.getEmail());
            ps.setString(4, u.getPhone());
            ps.setString(5, passwordHash);
            ps.setString(6, u.getAccountStatus());
            ps.setObject(7, now);
            ps.setObject(8, now);
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) {
                k.next();
                return k.getLong(1);
            }
        }
    }

    /** Updates name, email, phone, role and status (not the password). */
    public boolean update(User u) throws SQLException {
        String sql = "UPDATE users SET role_id = (SELECT role_id FROM roles WHERE role_name = ?), full_name = ?, email = ?, "
                   + "phone = ?, account_status = ? WHERE user_id = ?";
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, u.getRoleName());
            ps.setString(2, u.getFullName());
            ps.setString(3, u.getEmail());
            ps.setString(4, u.getPhone());
            ps.setString(5, u.getAccountStatus());
            ps.setLong(6, u.getId());
            return ps.executeUpdate() == 1;
        }
    }

    public boolean setPassword(long userId, String passwordHash) throws SQLException {
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE users SET password_hash = ? WHERE user_id = ?")) {
            ps.setString(1, passwordHash);
            ps.setLong(2, userId);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean setStatus(long userId, String status) throws SQLException {
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE users SET account_status = ? WHERE user_id = ?")) {
            ps.setString(1, status);
            ps.setLong(2, userId);
            return ps.executeUpdate() == 1;
        }
    }

    private static User map(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getLong("user_id"));
        u.setRoleName(rs.getString("role_name"));
        u.setFullName(rs.getString("full_name"));
        u.setEmail(rs.getString("email"));
        u.setPhone(rs.getString("phone"));
        u.setPasswordHash(rs.getString("password_hash").trim());
        u.setAccountStatus(rs.getString("account_status"));
        u.setCreatedAt(rs.getObject("created_at", LocalDateTime.class));
        return u;
    }
}
