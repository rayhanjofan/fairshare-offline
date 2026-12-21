package id.ac.polinema.repository;

import id.ac.polinema.model.Team;
import java.util.List;

/**
 * Kontrak repository untuk data kelompok.
 */
public interface TeamRepository {

    void save(Team team);

    void deleteById(int id);

    List<Team> findAll();

    Team findById(int id);
}
