package id.ac.polinema.repository;

import id.ac.polinema.model.Team;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.ResultSetHandler;
import org.sqlite.SQLiteDataSource;

/**
 * Implementasi TeamRepository berbasis JDBC/SQLite menggunakan Apache Commons DbUtils.
 */
public class JdbcTeamRepository implements TeamRepository {

    private final QueryRunner run;

    public JdbcTeamRepository() {
        this("fairshare.db");
    }

    public JdbcTeamRepository(String databasePath) {
        SQLiteDataSource dataSource = new SQLiteDataSource();
        dataSource.setUrl("jdbc:sqlite:" + databasePath);
        this.run = new QueryRunner(dataSource);
        createTableIfNotExists();
        seedDefaultTeams();
    }

    private void createTableIfNotExists() {
        String sql = "CREATE TABLE IF NOT EXISTS teams ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "class_name TEXT NOT NULL, "
                + "team_name TEXT NOT NULL, "
                + "project_title TEXT NOT NULL)";
        try {
            run.update(sql);
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal membuat tabel teams", e);
        }
    }

    private void seedDefaultTeams() {
        if (!findAll().isEmpty()) {
            return;
        }
        save(new Team("TI-2A", "Kelompok 1", "FairShare Desk"));
        save(new Team("TI-2A", "Kelompok 2", "Aplikasi Jadwal Lab"));
    }

    @Override
    public void save(Team team) {
        String sql = "INSERT INTO teams (class_name, team_name, project_title) VALUES (?, ?, ?)";
        try {
            run.update(sql, team.getClassName(), team.getTeamName(), team.getProjectTitle());
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal menyimpan kelompok: " + team.getTeamName(), e);
        }
    }

    @Override
    public void deleteById(int id) {
        String sql = "DELETE FROM teams WHERE id = ?";
        try {
            run.update(sql, id);
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal menghapus kelompok id " + id, e);
        }
    }

    @Override
    public List<Team> findAll() {
        String sql = "SELECT id, class_name, team_name, project_title FROM teams ORDER BY id ASC";
        try {
            return run.query(sql, new TeamListHandler());
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal memuat daftar kelompok", e);
        }
    }

    @Override
    public Team findById(int id) {
        String sql = "SELECT id, class_name, team_name, project_title FROM teams WHERE id = ?";
        try {
            return run.query(sql, new TeamHandler(), id);
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal mencari kelompok id " + id, e);
        }
    }

    private static Team mapRow(ResultSet rs) throws SQLException {
        return new Team(
                rs.getInt("id"),
                rs.getString("class_name"),
                rs.getString("team_name"),
                rs.getString("project_title")
        );
    }

    private static class TeamHandler implements ResultSetHandler<Team> {
        @Override
        public Team handle(ResultSet rs) throws SQLException {
            return rs.next() ? mapRow(rs) : null;
        }
    }

    private static class TeamListHandler implements ResultSetHandler<List<Team>> {
        @Override
        public List<Team> handle(ResultSet rs) throws SQLException {
            List<Team> teams = new ArrayList<>();
            while (rs.next()) {
                teams.add(mapRow(rs));
            }
            return teams;
        }
    }
}
