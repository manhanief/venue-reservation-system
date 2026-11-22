package vrs.service;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;
import org.mindrot.jbcrypt.BCrypt;
import vrs.dao.UserAdminDao;
import vrs.model.User;
import vrs.util.AppClock;
import vrs.util.Validator;

/**
 * Account management by administrators (Flow 3e). There is no self-registration:
 * only an administrator can create accounts, set roles, reset passwords and deactivate accounts.
 */
public class UserAdminService {

    /** 8–72 characters (BCrypt limit) with at least one letter and one digit. */
    private static final Pattern PASSWORD = Pattern.compile("^(?=.*[A-Za-z])(?=.*\\d).{8,72}$");
    private static final Pattern PHONE = Pattern.compile("^[0-9+\\- ]{7,20}$");

    private final UserAdminDao dao = new UserAdminDao();

    /** Raw form values, kept so the modal can be shown again exactly as typed (passwords are never shown again). */
    public record Form(String userId, String fullName, String email, String phone, String role, boolean active) {
        public String getUserId() { return userId; }
        public String getFullName() { return fullName; }
        public String getEmail() { return email; }
        public String getPhone() { return phone; }
        public String getRole() { return role; }
        public boolean isActive() { return active; }
        public boolean isEdit() { return userId != null && !userId.isBlank(); }
    }

    /** Server-side password rule (also checked in the browser). Returns an error message or null. */
    public static String passwordProblem(String password, String confirm) {
        if (password == null || !PASSWORD.matcher(password).matches()) {
            return "Use 8 to 72 characters with at least one letter and one number.";
        }
        if (!password.equals(confirm)) {
            return "The two passwords do not match.";
        }
        return null;
    }

    /**
     * Adds (with a first password) or edits an account.
     * @param actingAdminId the administrator doing it (cannot remove their own admin rights or deactivate themself)
     */
    public void save(long actingAdminId, Form f, String password, String confirm) throws BookingException, SQLException {
        Map<String, String> errors = new LinkedHashMap<>();
        String name = f.fullName() == null ? "" : f.fullName().trim();
        String email = f.email() == null ? "" : f.email().trim().toLowerCase();
        String phone = f.phone() == null ? "" : f.phone().trim();
        if (name.length() < 3 || name.length() > 100) {
            errors.put("fullName", "Full name is required (3 to 100 characters).");
        }
        if (!Validator.isEmail(email)) {
            errors.put("email", "Enter a valid email address, e.g. name@student.example.edu.my.");
        }
        if (!phone.isEmpty() && !PHONE.matcher(phone).matches()) {
            errors.put("phone", "Use 7 to 20 digits, spaces, + or -.");
        }
        if (!User.ROLE_ADMIN.equals(f.role()) && !User.ROLE_APPLICANT.equals(f.role())) {
            errors.put("role", "Choose Applicant or Administrator.");
        }
        Long id = null;
        if (f.isEdit()) {
            Integer parsed = Validator.toInt(f.userId());
            id = parsed == null ? -1L : parsed.longValue();
        } else {
            String pw = passwordProblem(password, confirm);
            if (pw != null) {
                errors.put("password", pw);
            }
        }
        if (!errors.containsKey("email") && dao.emailTaken(email, id)) {
            errors.put("email", "An account with this email already exists.");
        }
        if (id != null && id == actingAdminId) {
            if (!User.ROLE_ADMIN.equals(f.role())) {
                errors.put("role", "You cannot remove your own administrator role.");
            }
            if (!f.active()) {
                errors.put("active", "You cannot deactivate your own account. Ask another administrator if needed.");
            }
        }
        if (!errors.isEmpty()) {
            throw new BookingException(errors.containsKey("email") && errors.get("email").startsWith("An account")
                    ? "Not saved yet. " + email + " is already registered, so please use another email."
                    : "The account was not saved. Please correct the highlighted fields.", errors);
        }

        User u = new User();
        u.setFullName(name);
        u.setEmail(email);
        u.setPhone(phone.isEmpty() ? null : phone);
        u.setRoleName(f.role());
        u.setAccountStatus(f.active() ? User.STATUS_ACTIVE : "Inactive");
        try {
            if (id != null) {
                u.setId(id);
                if (!dao.update(u)) {
                    throw new BookingException("Sorry, we could not find this account. It may have been removed.");
                }
            } else {
                dao.insert(u, BCrypt.hashpw(password, BCrypt.gensalt(10)), AppClock.now());
            }
        } catch (SQLIntegrityConstraintViolationException dup) {
            // UNIQUE(email) caught an account saved by someone else a moment ago (ORA-00001)
            throw new BookingException("Not saved yet. " + email + " is already registered, so please use another email.",
                    Map.of("email", "An account with this email already exists."));
        }
    }

    /** Sets a new password chosen by the administrator (stored as a BCrypt hash). */
    public void resetPassword(long userId, String password, String confirm) throws BookingException, SQLException {
        String problem = passwordProblem(password, confirm);
        if (problem != null) {
            throw new BookingException("Password not changed yet. " + problem, Map.of("password", problem));
        }
        if (!dao.setPassword(userId, BCrypt.hashpw(password, BCrypt.gensalt(10)))) {
            throw new BookingException("Sorry, we could not find this account. It may have been removed.");
        }
    }

    /** Deactivate (cannot log in) or reactivate. An administrator cannot deactivate themself. */
    public void setActive(long actingAdminId, long userId, boolean active) throws BookingException, SQLException {
        if (!active && userId == actingAdminId) {
            throw new BookingException("You cannot deactivate your own account. Ask another administrator if needed.");
        }
        if (!dao.setStatus(userId, active ? User.STATUS_ACTIVE : "Inactive")) {
            throw new BookingException("Sorry, we could not find this account. It may have been removed.");
        }
    }
}
