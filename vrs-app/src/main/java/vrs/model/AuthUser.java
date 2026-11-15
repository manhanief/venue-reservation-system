package vrs.model;

import java.io.Serializable;

/**
 * The logged-in user as stored in the HTTP session (no password hash).
 * Read in JSP as ${sessionScope.authUser.fullName} etc.
 */
public class AuthUser implements Serializable {

    private static final long serialVersionUID = 1L;

    private final long id;
    private final String fullName;
    private final String email;
    private final String role;

    public AuthUser(long id, String fullName, String email, String role) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
    }

    public static AuthUser of(User u) {
        return new AuthUser(u.getId(), u.getFullName(), u.getEmail(), u.getRoleName());
    }

    public long getId() { return id; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getRole() { return role; }

    public boolean isAdmin() {
        return User.ROLE_ADMIN.equals(role);
    }

    public boolean isApplicant() {
        return User.ROLE_APPLICANT.equals(role);
    }

    /** Two-letter avatar, e.g. "Aina Sofea (dummy)" -> "AS". */
    public String getInitials() {
        StringBuilder sb = new StringBuilder();
        for (String part : fullName.replaceAll("\\(.*?\\)", "").trim().split("\\s+")) {
            if (!part.isEmpty() && sb.length() < 2) {
                sb.append(Character.toUpperCase(part.charAt(0)));
            }
        }
        return sb.toString();
    }

    /** Text for the role pill in the navbar. */
    public String getRoleLabel() {
        return isAdmin() ? "Admin" : "Applicant";
    }
}
