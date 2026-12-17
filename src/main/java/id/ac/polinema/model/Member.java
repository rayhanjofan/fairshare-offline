package id.ac.polinema.model;

/**
 * Model ringan entitas Anggota Tim untuk relasi kontribusi dan integrasi modul anggota.
 *
 * @author jopan
 */
public class Member {

    private String nim;
    private String name;
    private String teamId;
    private String teamRole;

    public Member(String nim, String name, String teamId, String teamRole) {
        this.nim = nim == null ? "" : nim.trim();
        this.name = name == null ? "" : name.trim();
        this.teamId = teamId == null ? "" : teamId.trim();
        this.teamRole = teamRole == null ? "" : teamRole.trim();
    }

    public String getNim() {
        return nim;
    }

    public void setNim(String nim) {
        this.nim = nim == null ? "" : nim.trim();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name == null ? "" : name.trim();
    }

    public String getTeamId() {
        return teamId;
    }

    public void setTeamId(String teamId) {
        this.teamId = teamId == null ? "" : teamId.trim();
    }

    public String getTeamRole() {
        return teamRole;
    }

    public void setTeamRole(String teamRole) {
        this.teamRole = teamRole == null ? "" : teamRole.trim();
    }

    @Override
    public String toString() {
        return name + " (" + nim + " - " + teamRole + ")";
    }
}
