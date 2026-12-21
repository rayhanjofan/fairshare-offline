package id.ac.polinema.config;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;
import javax.sql.DataSource;
import org.postgresql.ds.PGSimpleDataSource;

/**
 * Utilitas konfigurasi koneksi PostgreSQL lokal menggunakan db.properties
 * dengan fallback environment variables (DB_URL, DB_USER, DB_PASSWORD).
 *
 * @author jopan
 */
public final class DatabaseConfig {

    public static final String DEFAULT_PROPERTIES_PATH = "db.properties";

    private DatabaseConfig() {
    }

    public static boolean hasPropertiesFile() {
        return hasPropertiesFile(DEFAULT_PROPERTIES_PATH);
    }

    public static boolean hasPropertiesFile(String propertiesPath) {
        if (propertiesPath == null || propertiesPath.isBlank()) {
            return false;
        }
        return Files.isRegularFile(Path.of(propertiesPath));
    }

    public static PGSimpleDataSource createPostgresDataSource() {
        return createPostgresDataSource(DEFAULT_PROPERTIES_PATH);
    }

    public static PGSimpleDataSource createPostgresDataSource(String propertiesPath) {
        Properties props = new Properties();
        if (hasPropertiesFile(propertiesPath)) {
            Path path = Path.of(propertiesPath);
            try (InputStreamReader reader = new InputStreamReader(
                    Files.newInputStream(path), StandardCharsets.UTF_8)) {
                props.load(reader);
            } catch (IOException e) {
                throw new IllegalStateException("Gagal membaca file konfigurasi " + propertiesPath, e);
            }
        }

        String url = resolveValue(props.getProperty("db.url"), "DB_URL");
        String user = resolveValue(props.getProperty("db.user"), "DB_USER");
        String password = resolvePassword(props.getProperty("db.password"), "DB_PASSWORD");

        if (url == null || url.isBlank()) {
            throw new IllegalStateException("Konfigurasi db.url / DB_URL tidak ditemukan.");
        }
        if (user == null || user.isBlank()) {
            throw new IllegalStateException("Konfigurasi db.user / DB_USER tidak ditemukan.");
        }

        PGSimpleDataSource dataSource = new PGSimpleDataSource();
        dataSource.setUrl(url.trim());
        dataSource.setUser(user.trim());
        dataSource.setPassword(password == null ? "" : password);
        dataSource.setConnectTimeout(5);
        return dataSource;
    }

    public static boolean testConnection(DataSource dataSource) {
        try {
            verifyConnection(dataSource);
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    public static void verifyConnection(DataSource dataSource) throws SQLException {
        if (dataSource == null) {
            throw new SQLException("DataSource tidak boleh null.");
        }
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("SELECT 1");
        }
    }

    private static String resolveValue(String propValue, String envKey) {
        if (propValue != null && !propValue.isBlank()) {
            return propValue.trim();
        }
        String envValue = System.getenv(envKey);
        return (envValue == null || envValue.isBlank()) ? null : envValue.trim();
    }

    private static String resolvePassword(String propValue, String envKey) {
        if (propValue != null && !propValue.isEmpty()) {
            return propValue;
        }
        String envValue = System.getenv(envKey);
        return envValue != null ? envValue : "";
    }
}
