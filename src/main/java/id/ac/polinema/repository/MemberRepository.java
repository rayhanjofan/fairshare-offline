package id.ac.polinema.repository;

import id.ac.polinema.model.Member;
import java.util.List;

/**
 * Kontrak repository untuk data anggota tim.
 */
public interface MemberRepository {

    void save(Member member);

    void deleteById(int id);

    void deleteByTeamId(int teamId);

    List<Member> findAll();

    List<Member> findByTeamId(int teamId);

    boolean existsByNim(String nim);

    boolean hasPmInTeam(int teamId);
}
