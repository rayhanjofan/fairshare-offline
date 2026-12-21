package id.ac.polinema.model;

/**
 * Model entitas Anggota Tim untuk modul Tim & Anggota serta relasi kontribusi.
 */
public class Member {

    private int id;
    private String nim;
    private String name;
    private String teamId;
    private String teamRole;

    public Member(String nim, String name, String teamId, String teamRole) {
        this.id = 0;
        this.nim = clean(nim);
        this.name = clean(name);
        this.teamId = clean(teamId);
        this.teamRole = clean(teamRole);
    }

    public Member(int teamId, String nim, String name, String teamRole) {
        this(0, teamId, nim, name, teamRole);
    }

    public Member(int id, int teamId, String nim, String name, String teamRole) {
        this.id = id;
        this.nim = clean(nim);
        this.name = clean(name);
        this.teamId = String.valueOf(teamId);
        this.teamRole = clean(teamRole);
    }

    public int getId() {
        return id;
    }

    public String getNim() {
        return nim;
    }

    public void setNim(String nim) {
        this.nim = clean(nim);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = clean(name);
    }

    public String getTeamId() {
        return teamId;
    }

    public int getTeamIdAsInt() {
        try {
            return Integer.parseInt(teamId);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public void setTeamId(String teamId) {
        this.teamId = clean(teamId);
    }

    public String getTeamRole() {
        return teamRole;
    }

    public void setTeamRole(String teamRole) {
        this.teamRole = clean(teamRole);
    }

    @Override
    public String toString() {
        return name + " (" + nim + " - " + teamRole + ")";
    }

    private static String clean(String value) {
        return value == null ? "" : value.trim();
    }
}
