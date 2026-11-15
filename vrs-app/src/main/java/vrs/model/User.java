package vrs.model;

/** A row of the USERS table joined with its role name. */
public class User {

    public static final String ROLE_ADMIN = "Administrator";
    public static final String ROLE_APPLICANT = "Applicant";
    public static final String STATUS_ACTIVE = "Active";

    private long id;
    private String roleName;
    private String fullName;
    private String email;
    private String phone;
    private String passwordHash;
    private String accountStatus;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getRoleName() { return roleName; }
    public void setRoleName(String roleName) { this.roleName = roleName; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getAccountStatus() { return accountStatus; }
    public void setAccountStatus(String accountStatus) { this.accountStatus = accountStatus; }

    private java.time.LocalDateTime createdAt;

    public java.time.LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(java.time.LocalDateTime createdAt) { this.createdAt = createdAt; }

    public boolean isAdmin() { return ROLE_ADMIN.equals(roleName); }

    /** e.g. "Mon, 5 Oct 2026" */
    public String getCreatedLabel() {
        return createdAt == null ? "" : vrs.util.AppClock.day(createdAt.toLocalDate());
    }

    /** Values for the Edit user modal. */
    public String getEditJson() {
        return vrs.util.Json.object("userId", String.valueOf(id), "fullName", fullName, "email", email,
                "phone", phone, "role", roleName, "active", String.valueOf(isActive()));
    }

    /** Values for the Reset password / Deactivate modals. */
    public String getActionJson() {
        return vrs.util.Json.object("userId", String.valueOf(id), "text:uname", fullName, "text:uemail", email);
    }

    public boolean isActive() {
        return STATUS_ACTIVE.equals(accountStatus);
    }
}
