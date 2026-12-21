package id.ac.polinema.repository;

import id.ac.polinema.PasswordHasher;
import id.ac.polinema.model.User;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.ResultSetHandler;
import org.sqlite.SQLiteDataSource;

/**
 * Implementasi UserRepository berbasis JDBC/SQLite dengan seeding akun default (fallback offline).
 *
 * @author jopan
 */
public class JdbcUserRepository implements UserRepository {

    private final QueryRunner run;

    public JdbcUserRepository(String databasePath) {
        SQLiteDataSource dataSource = new SQLiteDataSource();
        dataSource.setUrl("jdbc:sqlite:" + databasePath);
        this.run = new QueryRunner(dataSource);
        createTableIfNotExists();
        seedDefaultUsers();
    }

    private void createTableIfNotExists() {
        String sql = "CREATE TABLE IF NOT EXISTS users ("
                + "id TEXT PRIMARY KEY, "
                + "username TEXT UNIQUE NOT NULL, "
                + "full_name TEXT NOT NULL, "
                + "password_hash TEXT NOT NULL, "
                + "role TEXT NOT NULL DEFAULT 'MAHASISWA')";
        try {
            run.update(sql);
            migrateLegacySchemaIfNeeded();
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to initialize SQLite users table", e);
        }
    }

    private void migrateLegacySchemaIfNeeded() throws SQLException {
        Set<String> cols = run.query("PRAGMA table_info(users)", rs -> {
            Set<String> names = new HashSet<>();
            while (rs.next()) {
                names.add(rs.getString("name").toLowerCase());
            }
            return names;
        });

        boolean needsMigration = !cols.contains("id") || !cols.contains("full_name") || !cols.contains("role");
        if (!needsMigration) {
            return;
        }

        run.update("ALTER TABLE users RENAME TO users_legacy");
        run.update("CREATE TABLE users ("
                + "id TEXT PRIMARY KEY, "
                + "username TEXT UNIQUE NOT NULL, "
                + "full_name TEXT NOT NULL, "
                + "password_hash TEXT NOT NULL, "
                + "role TEXT NOT NULL DEFAULT 'MAHASISWA')");
        run.update("INSERT INTO users (id, username, full_name, password_hash, role) "
                + "SELECT username, username, username, password_hash, "
                + "CASE WHEN LOWER(username) LIKE 'dosen%' THEN 'DOSEN' "
                + "WHEN LOWER(username) LIKE 'pm%' OR LOWER(username) = 'jofan' THEN 'PM' "
                + "ELSE 'MAHASISWA' END "
                + "FROM users_legacy");
        run.update("DROP TABLE users_legacy");
    }

    public void seedDefaultUsers() {
        addUserIfMissing("USR-DOSEN", "dosen", "Dr. Andi Wijaya", "dosen123", User.Role.DOSEN);
        addUserIfMissing("USR-PM", "jofan", "Rayhan Jofan Halim", "pm123", User.Role.PM);
        addUserIfMissing("USR-MHS1", "mhs1", "Budi Santoso", "mhs123", User.Role.MAHASISWA);
    }

    private void addUserIfMissing(String id, String username, String fullName, String plainPassword, User.Role role) {
        if (findByUsername(username) == null) {
            save(new User(id, username, fullName, PasswordHasher.hash(plainPassword), role));
        }
    }

    @Override
    public void save(User user) {
        Objects.requireNonNull(user, "User must not be null");
        String id = (user.getId() == null || user.getId().isBlank())
                ? "USR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase()
                : user.getId().trim();
        String sql = "INSERT INTO users (id, username, full_name, password_hash, role) VALUES (?, ?, ?, ?, ?)";
        try {
            run.update(sql,
                    id,
                    user.getUsername().trim(),
                    user.getFullName().trim(),
                    user.getPasswordHash(),
                    user.getRole().name());
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to save user " + user.getUsername(), e);
        }
    }

    @Override
    public User findByUsername(String username) {
        if (username == null || username.isBlank()) {
            return null;
        }
        String sql = "SELECT id, username, full_name, password_hash, role FROM users WHERE username = ?";
        try {
            return run.query(sql, rs -> rs.next() ? mapRow(rs) : null, username.trim());
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to find user " + username, e);
        }
    }

    @Override
    public List<User> findAll() {
        String sql = "SELECT id, username, full_name, password_hash, role FROM users ORDER BY username ASC";
        try {
            return run.query(sql, new UserListHandler());
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to list SQLite users", e);
        }
    }

    private static User mapRow(ResultSet rs) throws SQLException {
        String roleText = rs.getString("role");
        User.Role role = User.Role.MAHASISWA;
        if (roleText != null && !roleText.isBlank()) {
            role = User.Role.valueOf(roleText.trim().toUpperCase());
        }
        return new User(
                rs.getString("id"),
                rs.getString("username"),
                rs.getString("full_name"),
                rs.getString("password_hash"),
                role
        );
    }

    private static class UserListHandler implements ResultSetHandler<List<User>> {
        @Override
        public List<User> handle(ResultSet rs) throws SQLException {
            List<User> list = new ArrayList<>();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        }
    }
}
