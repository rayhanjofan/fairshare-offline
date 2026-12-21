package id.ac.polinema.repository;

import id.ac.polinema.config.DatabaseConfig;
import id.ac.polinema.model.CodingContribution;
import id.ac.polinema.model.ContributionItem;
import id.ac.polinema.model.DesignContribution;
import id.ac.polinema.model.DocumentContribution;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import javax.sql.DataSource;
import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.ResultSetHandler;

/**
 * Implementasi ContributionRepository berbasis JDBC PostgreSQL menggunakan Apache Commons DbUtils.
 * Mendukung operasi CRUD penuh, parameterized query, nullable foreign key, dan rekonstruksi polimorfik.
 *
 * @author jopan
 */
public class PostgresContributionRepository implements ContributionRepository {

    private static final String COLUMNS =
            "id, team_id, task_id, member_name, task_title, hours_spent, contribution_type, review_note, verification_status";

    private final QueryRunner run;

    public PostgresContributionRepository() {
        this(DatabaseConfig.createPostgresDataSource());
    }

    public PostgresContributionRepository(DataSource dataSource) {
        Objects.requireNonNull(dataSource, "DataSource must not be null");
        this.run = new QueryRunner(dataSource);
        createTableIfNotExists();
    }

    private void createTableIfNotExists() {
        String sql = "CREATE TABLE IF NOT EXISTS contributions ("
                + "id VARCHAR(64) PRIMARY KEY, "
                + "team_id VARCHAR(64), "
                + "task_id VARCHAR(64), "
                + "member_name VARCHAR(120) NOT NULL, "
                + "task_title VARCHAR(200) NOT NULL, "
                + "hours_spent DOUBLE PRECISION NOT NULL, "
                + "contribution_type VARCHAR(32) NOT NULL, "
                + "review_note TEXT, "
                + "verification_status VARCHAR(32) NOT NULL DEFAULT 'PENDING', "
                + "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP)";
        try {
            run.update(sql);
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to initialize PostgreSQL contributions table", e);
        }
    }

    /**
     * Memastikan data induk minimal (teams, team_members, tasks) tersedia sebelum seeding
     * kontribusi contoh agar foreign key constraint pada PostgreSQL terpenuhi.
     */
    public void ensureSampleParentReferencesExist() {
        String insertTeamSql = "INSERT INTO teams (team_id, class_name, team_name, project_title) "
                + "VALUES (?, ?, ?, ?) ON CONFLICT (team_id) DO NOTHING";
        String insertMemberSql = "INSERT INTO team_members (nim, team_id, name, team_role) "
                + "VALUES (?, ?, ?, ?) ON CONFLICT (nim) DO NOTHING";
        String insertTaskSql = "INSERT INTO tasks (task_id, team_id, title, category, estimated_hours, assignee_nim, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?) ON CONFLICT (task_id) DO NOTHING";
        try {
            run.update(insertTeamSql, "TM-01", "TI-2A", "Tim Alpha", "FairShare Desk");
            run.update(insertTeamSql, "TM-02", "TI-2B", "Tim Beta", "Smart Campus Audit");

            run.update(insertMemberSql, "244107020001", "TM-01", "Rayhan Jofan", "PM");
            run.update(insertMemberSql, "244107020002", "TM-01", "Nadia Putri", "UI/UX Designer");
            run.update(insertMemberSql, "244107020003", "TM-01", "Rian Pratama", "Backend Dev");
            run.update(insertMemberSql, "244107020004", "TM-02", "Sari Dewi", "QA & Docs");

            run.update(insertTaskSql, "TSK-01", "TM-01",
                    "Integrasi JDBC SQLite & CRUD Repository", "CODING", 4.5, "244107020001", "IN_PROGRESS");
            run.update(insertTaskSql, "TSK-02", "TM-01",
                    "Wireframe Dashboard & Audit Swing", "DESIGN", 3.0, "244107020002", "DONE");
            run.update(insertTaskSql, "TSK-03", "TM-01",
                    "Penyusunan Dokumentasi ERD & SRS", "DOCUMENT", 2.5, "244107020003", "TODO");
            run.update(insertTaskSql, "TSK-04", "TM-02",
                    "Validasi Input Form Dialog Kontribusi", "CODING", 3.5, "244107020004", "IN_PROGRESS");
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to seed parent reference tables in PostgreSQL", e);
        }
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
                    toNullable(item.getTeamId()),
                    toNullable(item.getTaskId()),
                    item.getMemberName(),
                    item.getTaskTitle(),
                    item.getHoursSpent(),
                    item.getContributionType(),
                    item.getReviewNote(),
                    item.getVerificationStatus());
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to save contribution to PostgreSQL: " + item.getId(), e);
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
                    toNullable(item.getTeamId()),
                    toNullable(item.getTaskId()),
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
            throw new IllegalStateException("Failed to update contribution in PostgreSQL: " + item.getId(), e);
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
            throw new IllegalStateException("Failed to delete contribution from PostgreSQL: " + id, e);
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
            throw new IllegalStateException("Failed to find contribution in PostgreSQL: " + id, e);
        }
    }

    @Override
    public List<ContributionItem> findAll() {
        String sql = "SELECT " + COLUMNS + " FROM contributions ORDER BY created_at ASC, id ASC";
        try {
            return run.query(sql, new ContributionListHandler());
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to load contributions from PostgreSQL", e);
        }
    }

    private static String toNullable(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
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
