package id.ac.polinema.repository;

import id.ac.polinema.model.CodingContribution;
import id.ac.polinema.model.ContributionItem;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.ResultSetHandler;
import org.sqlite.SQLiteDataSource;

/**
 * Implementasi ContributionRepository berbasis JDBC/SQLite menggunakan Apache Commons DbUtils.
 *
 * @author jopan
 */
public class JdbcContributionRepository implements ContributionRepository {

    private final QueryRunner run;

    public JdbcContributionRepository(String databasePath) {
        SQLiteDataSource dataSource = new SQLiteDataSource();
        dataSource.setUrl("jdbc:sqlite:" + databasePath);
        this.run = new QueryRunner(dataSource);
        createTableIfNotExists();
    }

    private void createTableIfNotExists() {
        String sql = "CREATE TABLE IF NOT EXISTS contributions ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "member_name TEXT NOT NULL, "
                + "task_title TEXT NOT NULL, "
                + "hours_spent REAL NOT NULL, "
                + "contribution_type TEXT NOT NULL, "
                + "review_note TEXT)";
        try {
            run.update(sql);
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to initialize contributions table", e);
        }
    }

    @Override
    public void save(ContributionItem item) {
        String sql = "INSERT INTO contributions "
                + "(member_name, task_title, hours_spent, contribution_type, review_note) "
                + "VALUES (?, ?, ?, ?, ?)";
        String type = (item instanceof CodingContribution) ? "CODING" : "CODING";
        try {
            run.update(sql,
                    item.getMemberName(),
                    item.getTaskTitle(),
                    item.getHoursSpent(),
                    type,
                    item.getReviewNote());
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to save contribution: " + item.getTaskTitle(), e);
        }
    }

    @Override
    public List<ContributionItem> findAll() {
        String sql = "SELECT member_name, task_title, hours_spent, contribution_type, review_note "
                + "FROM contributions ORDER BY id ASC";
        try {
            return run.query(sql, new ContributionListHandler());
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to load contributions", e);
        }
    }

    private static ContributionItem mapRow(ResultSet rs) throws SQLException {
        String memberName = rs.getString("member_name");
        String taskTitle = rs.getString("task_title");
        double hoursSpent = rs.getDouble("hours_spent");
        String reviewNote = rs.getString("review_note");
        return new CodingContribution(memberName, taskTitle, hoursSpent, reviewNote);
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
