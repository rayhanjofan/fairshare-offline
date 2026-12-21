package id.ac.polinema.model;

/**
 * Model data pengguna untuk autentikasi login dan kontrol akses berbasis peran.
 *
 * @author jopan
 */
public class User {

    public enum Role {
        DOSEN,
        PM,
        MAHASISWA
    }

    private final String id;
    private final String username;
    private final String fullName;
    private final String passwordHash;
    private final Role role;

    public User(String username, String passwordHash) {
        this(username, username, username, passwordHash, inferRoleFromUsername(username));
    }

    public User(String id, String username, String fullName, Role role) {
        this(id, username, fullName, "", role);
    }

    public User(String id, String username, String fullName, String passwordHash, Role role) {
        this.id = id == null ? "" : id.trim();
        this.username = username == null ? "" : username.trim();
        this.fullName = (fullName == null || fullName.isBlank()) ? this.username : fullName.trim();
        this.passwordHash = passwordHash == null ? "" : passwordHash;
        this.role = role == null ? Role.MAHASISWA : role;
    }

    private static Role inferRoleFromUsername(String username) {
        if (username == null) {
            return Role.MAHASISWA;
        }
        String lower = username.toLowerCase();
        if (lower.startsWith("dosen")) {
            return Role.DOSEN;
        }
        if (lower.startsWith("pm")) {
            return Role.PM;
        }
        return Role.MAHASISWA;
    }

    public String getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getFullName() {
        return fullName;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public Role getRole() {
        return role;
    }

    @Override
    public String toString() {
        return fullName + " (" + role + ")";
    }
}
