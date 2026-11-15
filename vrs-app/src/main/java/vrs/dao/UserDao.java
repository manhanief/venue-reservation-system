package vrs.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import vrs.model.User;
import vrs.util.ConnectionFactory;

/** Data access for USERS (PreparedStatement only). */
public class UserDao {

    private static final String SELECT =
            "SELECT u.user_id, r.role_name, u.full_name, u.email, u.phone, u.password_hash, u.account_status "
          + "FROM users u JOIN roles r ON r.role_id = u.role_id ";

    /** Finds a user by email, ignoring upper/lower case. */
    public Optional<User> findByEmail(String email) throws SQLException {
        String sql = SELECT + "WHERE LOWER(u.email) = LOWER(?)";
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    /** "Active|Applicant" style snapshot used by the AuthFilter to notice deactivated or changed accounts. */
    public Optional<String> statusAndRole(long userId) throws SQLException {
        String sql = "SELECT u.account_status || '|' || r.role_name FROM users u JOIN roles r ON r.role_id = u.role_id WHERE u.user_id = ?";
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(rs.getString(1)) : Optional.empty();
            }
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
        return u;
    }
}
