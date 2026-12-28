package noorlearn.model;

/**
 * Entity class: a registered user of the NoorLearn platform.
 * The password is never stored in plain text; only a salted
 * SHA-256 hash is kept (see noorlearn.security.PasswordHasher).
 */
public class User {

    public enum Role { STUDENT, INSTRUCTOR, ADMIN }

    private final int id;
    private final String fullName;
    private final String email;
    private final String passwordHash;
    private final String salt;
    private final Role role;

    public User(int id, String fullName, String email,
                String passwordHash, String salt, Role role) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.passwordHash = passwordHash;
        this.salt = salt;
        this.role = role;
    }

    public int getId()           { return id; }
    public String getFullName()  { return fullName; }
    public String getEmail()     { return email; }
    public String getPasswordHash() { return passwordHash; }
    public String getSalt()      { return salt; }
    public Role getRole()        { return role; }

    /** One line of the users data file: id|name|email|hash|salt|role */
    public String toRecord() {
        return id + "|" + fullName + "|" + email + "|" + passwordHash
                + "|" + salt + "|" + role.name();
    }

    public static User fromRecord(String line) {
        String[] p = line.split("\\|", -1);
        return new User(Integer.parseInt(p[0]), p[1], p[2], p[3], p[4],
                Role.valueOf(p[5]));
    }
}
