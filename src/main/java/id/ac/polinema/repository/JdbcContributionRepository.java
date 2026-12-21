package id.ac.polinema.repository;

import id.ac.polinema.model.CodingContribution;
import id.ac.polinema.model.ContributionItem;
import id.ac.polinema.model.DesignContribution;
import id.ac.polinema.model.DocumentContribution;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.ResultSetHandler;
import org.sqlite.SQLiteDataSource;

/**
 * Implementasi ContributionRepository berbasis JDBC/SQLite menggunakan Apache Commons DbUtils.
 * Mendukung operasi CRUD penuh, parameterized query (anti SQL injection), dan rekonstruksi polimorfik.
 *
 * @author jopan
 */
public class JdbcContributionRepository implements ContributionRepository {

    private static final String COLUMNS =
            "id, team_id, task_id, member_name, task_title, hours_spent, contribution_type, review_note, verification_status";

    private final QueryRunner run;

    public JdbcContributionRepository(String databasePath) {
        SQLiteDataSource dataSource = new SQLiteDataSource();
        dataSource.setUrl("jdbc:sqlite:" + databasePath);
        this.run = new QueryRunner(dataSource);
        createTableIfNotExists();
    }

    private void createTableIfNotExists() {
        String sql = "CREATE TABLE IF NOT EXISTS contributions ("
                + "id TEXT PRIMARY KEY, "
                + "team_id TEXT, "
                + "task_id TEXT, "
                + "member_name TEXT NOT NULL, "
                + "task_title TEXT NOT NULL, "
                + "hours_spent REAL NOT NULL, "
                + "contribution_type TEXT NOT NULL, "
                + "review_note TEXT, "
                + "verification_status TEXT NOT NULL DEFAULT 'PENDING')";
        try {
            run.update(sql);
            migrateLegacySchemaIfNeeded();
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to initialize contributions table", e);
        }
    }

    private void migrateLegacySchemaIfNeeded() throws SQLException {
        Set<String> existingColumns = run.query("PRAGMA table_info(contributions)", rs -> {
            Set<String> cols = new HashSet<>();
            while (rs.next()) {
                cols.add(rs.getString("name").toLowerCase());
            }
            return cols;
        });

        boolean needsMigration = !existingColumns.contains("team_id")
                || !existingColumns.contains("task_id")
                || !existingColumns.contains("verification_status");
        if (!needsMigration) {
            return;
        }

        run.update("ALTER TABLE contributions RENAME TO contributions_legacy");
        run.update("CREATE TABLE contributions ("
                + "id TEXT PRIMARY KEY, "
                + "team_id TEXT, "
                + "task_id TEXT, "
                + "member_name TEXT NOT NULL, "
                + "task_title TEXT NOT NULL, "
                + "hours_spent REAL NOT NULL, "
                + "contribution_type TEXT NOT NULL, "
                + "review_note TEXT, "
                + "verification_status TEXT NOT NULL DEFAULT 'PENDING')");
        run.update("INSERT INTO contributions (id, team_id, task_id, member_name, task_title, hours_spent, contribution_type, review_note, verification_status) "
                + "SELECT 'LOG-' || printf('%04d', CAST(id AS INTEGER)), '', '', member_name, task_title, hours_spent, contribution_type, "
                + "COALESCE(review_note, ''), "
                + "CASE WHEN TRIM(COALESCE(review_note, '')) <> '' THEN 'VERIFIED' ELSE 'PENDING' END "
                + "FROM contributions_legacy");
        run.update("DROP TABLE contributions_legacy");
    }

    @Override
    public void save(ContributionItem item) {
        Objects.requireNonNull(item, "ContributionItem must not be null");
        String sql = "INSERT INTO contributions "
                + "(id, team_id, task_id, member_name, task_title, hours_spent, contribution_type, review_note, verification_status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try {
            run.update(sql,
                    item.getId(),
                    item.getTeamId(),
                    item.getTaskId(),
                    item.getMemberName(),
                    item.getTaskTitle(),
                    item.getHoursSpent(),
                    item.getContributionType(),
                    item.getReviewNote(),
                    item.getVerificationStatus());
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to save contribution: " + item.getTaskTitle(), e);
        }
    }

    @Override
    public void update(ContributionItem item) {
        Objects.requireNonNull(item, "ContributionItem must not be null");
        String sql = "UPDATE contributions SET "
                + "team_id = ?, task_id = ?, member_name = ?, task_title = ?, "
                + "hours_spent = ?, contribution_type = ?, review_note = ?, verification_status = ? "
                + "WHERE id = ?";
        try {
            int updated = run.update(sql,
                    item.getTeamId(),
                    item.getTaskId(),
                    item.getMemberName(),
                    item.getTaskTitle(),
                    item.getHoursSpent(),
                    item.getContributionType(),
                    item.getReviewNote(),
                    item.getVerificationStatus(),
                    item.getId());
            if (updated == 0) {
                throw new IllegalArgumentException("Contribution not found for update: " + item.getId());
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to update contribution: " + item.getId(), e);
        }
    }

    @Override
    public void deleteById(String id) {
        if (id == null || id.isBlank()) {
            return;
        }
        String sql = "DELETE FROM contributions WHERE id = ?";
        try {
            run.update(sql, id.trim());
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to delete contribution: " + id, e);
        }
    }

    @Override
    public ContributionItem findById(String id) {
        if (id == null || id.isBlank()) {
            return null;
        }
        String sql = "SELECT " + COLUMNS + " FROM contributions WHERE id = ?";
        try {
            return run.query(sql, rs -> rs.next() ? mapRow(rs) : null, id.trim());
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to find contribution: " + id, e);
        }
    }

    @Override
    public List<ContributionItem> findAll() {
        String sql = "SELECT " + COLUMNS + " FROM contributions ORDER BY rowid ASC";
        try {
            return run.query(sql, new ContributionListHandler());
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to load contributions", e);
        }
    }

    private static ContributionItem mapRow(ResultSet rs) throws SQLException {
        String id = rs.getString("id");
        String teamId = rs.getString("team_id");
        String taskId = rs.getString("task_id");
        String memberName = rs.getString("member_name");
        String taskTitle = rs.getString("task_title");
        double hoursSpent = rs.getDouble("hours_spent");
        String type = rs.getString("contribution_type");
        String reviewNote = rs.getString("review_note");
        String verificationStatus = rs.getString("verification_status");

        String normalizedType = (type == null) ? CodingContribution.TYPE : type.trim().toUpperCase();
        return switch (normalizedType) {
            case DocumentContribution.TYPE -> new DocumentContribution(
                    id, teamId, taskId, memberName, taskTitle, hoursSpent, reviewNote, verificationStatus);
            case DesignContribution.TYPE -> new DesignContribution(
                    id, teamId, taskId, memberName, taskTitle, hoursSpent, reviewNote, verificationStatus);
            default -> new CodingContribution(
                    id, teamId, taskId, memberName, taskTitle, hoursSpent, reviewNote, verificationStatus);
        };
    }

    private static class ContributionListHandler implements ResultSetHandler<List<ContributionItem>> {
        @Override
        public List<ContributionItem> handle(ResultSet rs) throws SQLException {
            List<ContributionItem> items = new ArrayList<>();
            while (rs.next()) {
                items.add(mapRow(rs));
            }
            return items;
        }
    }
}
