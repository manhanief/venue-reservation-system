package vrs.service;

import java.sql.SQLException;
import java.util.Optional;
import org.mindrot.jbcrypt.BCrypt;
import vrs.dao.UserDao;
import vrs.model.User;

/** Login rules (Flow 1, steps 1.10–1.13). */
public class AuthService {

    public enum Outcome { OK, INVALID_CREDENTIALS, INACTIVE }

    /** Result of a login attempt; user is set only when outcome is OK. */
    public record LoginResult(Outcome outcome, User user) { }

    /**
     * Used when the email does not exist, so a wrong email takes as long as a wrong
     * password (an attacker cannot tell which emails are registered).
     * It is the BCrypt hash of a random string nobody knows.
     */
    private static final String DUMMY_HASH = BCrypt.hashpw("not-a-real-password", BCrypt.gensalt(10));

    private final UserDao userDao;

    public AuthService() {
        this(new UserDao());
    }

    public AuthService(UserDao userDao) {
        this.userDao = userDao;
    }

    public LoginResult login(String email, String password) throws SQLException {
        Optional<User> found = userDao.findByEmail(email);
        String hash = found.map(User::getPasswordHash).orElse(DUMMY_HASH);
        boolean matches;
        try {
            matches = BCrypt.checkpw(password, hash);
        } catch (IllegalArgumentException badHash) {
            matches = false;
        }
        if (found.isEmpty() || !matches) {
            return new LoginResult(Outcome.INVALID_CREDENTIALS, null);
        }
        // Checked only after the password matched, so the message never reveals that an email exists.
        if (!found.get().isActive()) {
            return new LoginResult(Outcome.INACTIVE, null);
        }
        return new LoginResult(Outcome.OK, found.get());
    }
}
