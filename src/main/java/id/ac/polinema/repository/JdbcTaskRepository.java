package id.ac.polinema.repository;

import id.ac.polinema.model.Task;
import id.ac.polinema.model.TaskCategory;
import id.ac.polinema.model.TaskStatus;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.ResultSetHandler;
import org.apache.commons.dbutils.handlers.ScalarHandler;
import org.sqlite.SQLiteDataSource;

/**
 * Implementasi TaskRepository berbasis JDBC/SQLite (Apache Commons DbUtils).
 */
public class JdbcTaskRepository implements TaskRepository {

    private static final String COLUMNS =
            "id, group_id, title, category, estimated_hours, assignee_nim, status";

    private final QueryRunner run;

    public JdbcTaskRepository(String databasePath) {
        SQLiteDataSource dataSource = new SQLiteDataSource();
        dataSource.setUrl("jdbc:sqlite:" + databasePath);
        this.run = new QueryRunner(dataSource);
        createTableIfNotExists();
    }

    private void createTableIfNotExists() {
        String sql = "CREATE TABLE IF NOT EXISTS tasks ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "group_id TEXT NOT NULL, "
                + "title TEXT NOT NULL, "
                + "category TEXT NOT NULL, "
                + "estimated_hours REAL NOT NULL, "
                + "assignee_nim TEXT NOT NULL, "
                + "status TEXT NOT NULL)";
        try {
            run.update(sql);
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to initialize tasks table", e);
        }
    }

    @Override
    public void save(Task task) {
        String sql = "INSERT INTO tasks (group_id, title, category, estimated_hours, assignee_nim, status) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try {
            Number key = run.insert(sql, new ScalarHandler<Number>(),
                    task.getGroupId(),
                    task.getTitle(),
                    task.getCategory().name(),
                    task.getEstimatedHours(),
                    task.getAssigneeNim(),
                    task.getStatus().name());
            task.setId(key.intValue());
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to save task: " + task.getTitle(), e);
        }
    }

    @Override
    public void update(Task task) {
        String sql = "UPDATE tasks SET group_id = ?, title = ?, category = ?, "
                + "estimated_hours = ?, assignee_nim = ?, status = ? WHERE id = ?";
        try {
            int rows = run.update(sql,
                    task.getGroupId(),
                    task.getTitle(),
                    task.getCategory().name(),
                    task.getEstimatedHours(),
                    task.getAssigneeNim(),
                    task.getStatus().name(),
                    task.getId());
            if (rows == 0) {
                throw new IllegalArgumentException("Task tidak ditemukan: " + task.getId());
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to update task: " + task.getId(), e);
        }
    }

    @Override
    public void delete(int id) {
        try {
            run.update("DELETE FROM tasks WHERE id = ?", id);
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to delete task: " + id, e);
        }
    }

    @Override
    public Task findById(int id) {
        try {
            List<Task> result = run.query(
                    "SELECT " + COLUMNS + " FROM tasks WHERE id = ?", new TaskListHandler(), id);
            return result.isEmpty() ? null : result.get(0);
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to load task: " + id, e);
        }
    }

    @Override
    public List<Task> findByGroup(String groupId) {
        try {
            return run.query(
                    "SELECT " + COLUMNS + " FROM tasks WHERE group_id = ? ORDER BY id ASC",
                    new TaskListHandler(), groupId);
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to load tasks for group: " + groupId, e);
        }
    }

    private static Task mapRow(ResultSet rs) throws SQLException {
        return new Task(
                rs.getInt("id"),
                rs.getString("group_id"),
                rs.getString("title"),
                TaskCategory.valueOf(rs.getString("category")),
                rs.getDouble("estimated_hours"),
                rs.getString("assignee_nim"),
                TaskStatus.valueOf(rs.getString("status")));
    }

    private static class TaskListHandler implements ResultSetHandler<List<Task>> {
        @Override
        public List<Task> handle(ResultSet rs) throws SQLException {
            List<Task> tasks = new ArrayList<>();
            while (rs.next()) {
                tasks.add(mapRow(rs));
            }
            return tasks;
        }
    }
}
