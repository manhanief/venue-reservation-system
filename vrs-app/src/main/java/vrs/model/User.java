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

    public boolean isActive() {
        return STATUS_ACTIVE.equals(accountStatus);
    }
}
