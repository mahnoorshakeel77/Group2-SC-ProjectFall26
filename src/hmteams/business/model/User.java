package hmteams.business.model;

import hmteams.business.util.PasswordUtil;

// One row of the users table. Students, teachers and administrators all log in through this class.
public class User {
    protected String userID;          // users.user_id   VARCHAR(20)
    protected String name;            // users.full_name VARCHAR(50)
    protected String email;           // users.email     VARCHAR(50), unique
    protected String passwordSalt;    // users.password_salt CHAR(32)
    protected String passwordHash;    // users.password_hash CHAR(64)
    protected Role role;              // users.role
    protected boolean active = true;  // users.is_active

    public User(String userID, String name, String email, String password, Role role) {
        this.userID = userID; this.name = name; this.email = email; this.role = role;
        setPassword(password);
    }

    public static User fromDatabase(String userID, String name, String email, String salt,
                                String hash, Role role, boolean active) {
                User u = new User(userID, name, email, "temporary", role);
                u.passwordSalt = salt; u.passwordHash = hash; u.active = active;
                return u;
        }

    public String getUserID() { return userID; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public Role getRole() { return role; }
    public boolean isActive() { return active; }
    public String getPasswordSalt() { return passwordSalt; }
    public String getPasswordHash() { return passwordHash; }
    public void setActive(boolean active) { this.active = active; }
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPassword(String plain) {
        this.passwordSalt = PasswordUtil.newSalt();
        this.passwordHash = PasswordUtil.hash(passwordSalt, plain);
    }
    public boolean passwordMatches(String entered) { return PasswordUtil.matches(passwordSalt, passwordHash, entered); }
    @Override public String toString() { return userID + " | " + name + " | " + (active ? "Active" : "Inactive"); }
}
