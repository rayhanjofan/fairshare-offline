package id.ac.polinema.model;

/**
 * Model data anggota tim dalam suatu kelompok.
 */
public class Member {

    private final int id;
    private final int teamId;
    private final String nim;
    private final String name;
    private final String teamRole;

    public Member(int teamId, String nim, String name, String teamRole) {
        this(0, teamId, nim, name, teamRole);
    }

    public Member(int id, int teamId, String nim, String name, String teamRole) {
        this.id = id;
        this.teamId = teamId;
        this.nim = nim;
        this.name = name;
        this.teamRole = teamRole;
    }

    public int getId() {
        return id;
    }

    public int getTeamId() {
        return teamId;
    }

    public String getNim() {
        return nim;
    }

    public String getName() {
        return name;
    }

    public String getTeamRole() {
        return teamRole;
    }
}
