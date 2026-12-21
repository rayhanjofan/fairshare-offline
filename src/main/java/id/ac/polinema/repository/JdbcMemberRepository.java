package id.ac.polinema.repository;

import id.ac.polinema.model.Member;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.ResultSetHandler;
import org.apache.commons.dbutils.handlers.ScalarHandler;
import org.sqlite.SQLiteDataSource;

/**
 * Implementasi MemberRepository berbasis JDBC/SQLite menggunakan Apache Commons DbUtils.
 */
public class JdbcMemberRepository implements MemberRepository {

    private final QueryRunner run;

    public JdbcMemberRepository() {
        this("fairshare.db");
    }

    public JdbcMemberRepository(String databasePath) {
        SQLiteDataSource dataSource = new SQLiteDataSource();
        dataSource.setUrl("jdbc:sqlite:" + databasePath);
        this.run = new QueryRunner(dataSource);
        createTableIfNotExists();
    }

    private void createTableIfNotExists() {
        String sql = "CREATE TABLE IF NOT EXISTS members ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "team_id INTEGER NOT NULL, "
                + "nim TEXT NOT NULL UNIQUE, "
                + "name TEXT NOT NULL, "
                + "team_role TEXT NOT NULL, "
                + "FOREIGN KEY (team_id) REFERENCES teams(id))";
        try {
            run.update(sql);
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal membuat tabel members", e);
        }
    }

    @Override
    public void save(Member member) {
        String sql = "INSERT INTO members (team_id, nim, name, team_role) VALUES (?, ?, ?, ?)";
        try {
            run.update(sql, member.getTeamIdAsInt(), member.getNim(), member.getName(), member.getTeamRole());
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal menyimpan anggota: " + member.getName(), e);
        }
    }

    @Override
    public void deleteById(int id) {
        String sql = "DELETE FROM members WHERE id = ?";
        try {
            run.update(sql, id);
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal menghapus anggota id " + id, e);
        }
    }

    @Override
    public void deleteByTeamId(int teamId) {
        String sql = "DELETE FROM members WHERE team_id = ?";
        try {
            run.update(sql, teamId);
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal menghapus anggota kelompok id " + teamId, e);
        }
    }

    @Override
    public List<Member> findAll() {
        String sql = "SELECT id, team_id, nim, name, team_role FROM members ORDER BY team_id ASC, id ASC";
        try {
            return run.query(sql, new MemberListHandler());
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal memuat daftar anggota", e);
        }
    }

    @Override
    public List<Member> findByTeamId(int teamId) {
        String sql = "SELECT id, team_id, nim, name, team_role FROM members WHERE team_id = ? ORDER BY id ASC";
        try {
            return run.query(sql, new MemberListHandler(), teamId);
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal memuat anggota kelompok id " + teamId, e);
        }
    }

    @Override
    public boolean existsByNim(String nim) {
        String sql = "SELECT COUNT(*) FROM members WHERE LOWER(TRIM(nim)) = LOWER(?)";
        try {
            Number count = run.query(sql, new ScalarHandler<>(), nim.trim());
            return count != null && count.intValue() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal mengecek duplikasi NIM", e);
        }
    }

    @Override
    public boolean hasPmInTeam(int teamId) {
        String sql = "SELECT COUNT(*) FROM members WHERE team_id = ? AND UPPER(TRIM(team_role)) = 'PM'";
        try {
            Number count = run.query(sql, new ScalarHandler<>(), teamId);
            return count != null && count.intValue() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal mengecek PM di kelompok id " + teamId, e);
        }
    }

    private static class MemberListHandler implements ResultSetHandler<List<Member>> {
        @Override
        public List<Member> handle(ResultSet rs) throws SQLException {
            List<Member> members = new ArrayList<>();
            while (rs.next()) {
                members.add(new Member(
                        rs.getInt("id"),
                        rs.getInt("team_id"),
                        rs.getString("nim"),
                        rs.getString("name"),
                        rs.getString("team_role")
                ));
            }
            return members;
        }
    }
}
