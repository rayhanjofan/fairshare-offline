package id.ac.polinema.repository;

import id.ac.polinema.PasswordHasher;
import id.ac.polinema.config.DatabaseConfig;
import id.ac.polinema.model.User;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import javax.sql.DataSource;
import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.ResultSetHandler;

/**
 * Implementasi UserRepository berbasis JDBC PostgreSQL (tabel public.users)
 * menggunakan DatabaseConfig, Apache Commons DbUtils QueryRunner, dan parameterized query.
 *
 * @author jopan
 */
public class PostgresUserRepository implements UserRepository {

    private final QueryRunner run;

    public PostgresUserRepository() {
        this(DatabaseConfig.createPostgresDataSource());
    }

    public PostgresUserRepository(DataSource dataSource) {
        Objects.requireNonNull(dataSource, "DataSource must not be null");
        this.run = new QueryRunner(dataSource);
        createTableIfNotExists();
    }

    private void createTableIfNotExists() {
        String sql = "CREATE TABLE IF NOT EXISTS users ("
                + "id VARCHAR(64) PRIMARY KEY, "
                + "username VARCHAR(64) UNIQUE NOT NULL, "
                + "full_name VARCHAR(120) NOT NULL, "
                + "password_hash VARCHAR(128) NOT NULL, "
                + "role VARCHAR(32) NOT NULL, "
                + "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP)";
        try {
            run.update(sql);
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to initialize PostgreSQL users table", e);
        }
    }

    /**
     * Seeding idempoten 3 akun uji awal memakai hash SHA-256 asli dari PasswordHasher.
     */
    public void seedDefaultUsers() {
        String sql = "INSERT INTO users (id, username, full_name, password_hash, role) "
                + "VALUES (?, ?, ?, ?, ?) ON CONFLICT (username) DO NOTHING";
        try {
            run.update(sql, "USR-DOSEN", "dosen", "Dr. Andi Wijaya",
                    PasswordHasher.hash("dosen123"), User.Role.DOSEN.name());
            run.update(sql, "USR-PM", "jofan", "Rayhan Jofan Halim",
                    PasswordHasher.hash("pm123"), User.Role.PM.name());
            run.update(sql, "USR-MHS1", "mhs1", "Budi Santoso",
                    PasswordHasher.hash("mhs123"), User.Role.MAHASISWA.name());
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to seed default users in PostgreSQL", e);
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
            throw new IllegalStateException("Failed to save user to PostgreSQL: " + user.getUsername(), e);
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
            throw new IllegalStateException("Failed to find user in PostgreSQL: " + username, e);
        }
    }

    @Override
    public List<User> findAll() {
        String sql = "SELECT id, username, full_name, password_hash, role FROM users ORDER BY created_at ASC, username ASC";
        try {
            return run.query(sql, new UserListHandler());
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to list users from PostgreSQL", e);
        }
    }

    public void deleteByUsername(String username) {
        if (username == null || username.isBlank()) {
            return;
        }
        String sql = "DELETE FROM users WHERE username = ?";
        try {
            run.update(sql, username.trim());
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to delete user from PostgreSQL: " + username, e);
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
