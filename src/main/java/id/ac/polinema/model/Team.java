package id.ac.polinema.model;

/**
 * Model entitas Tim/Kelompok proyek untuk modul Tim & Anggota serta relasi kontribusi.
 */
public class Team {

    private int id;
    private String teamId;
    private String className;
    private String teamName;
    private String projectTitle;

    public Team(String teamId, String className, String teamName, String projectTitle) {
        this.teamId = clean(teamId);
        this.id = parseIntOrZero(this.teamId);
        this.className = clean(className);
        this.teamName = clean(teamName);
        this.projectTitle = clean(projectTitle);
    }

    public Team(String className, String teamName, String projectTitle) {
        this(0, className, teamName, projectTitle);
    }

    public Team(int id, String className, String teamName, String projectTitle) {
        this.id = id;
        this.teamId = (id > 0) ? String.valueOf(id) : "";
        this.className = clean(className);
        this.teamName = clean(teamName);
        this.projectTitle = clean(projectTitle);
    }

    public int getId() {
        return id;
    }

    public String getTeamId() {
        return teamId;
    }

    public void setTeamId(String teamId) {
        this.teamId = clean(teamId);
        this.id = parseIntOrZero(this.teamId);
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = clean(className);
    }

    public String getTeamName() {
        return teamName;
    }

    public void setTeamName(String teamName) {
        this.teamName = clean(teamName);
    }

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = clean(projectTitle);
    }

    @Override
    public String toString() {
        return teamName + " (" + className + ") - " + projectTitle;
    }

    private static String clean(String value) {
        return value == null ? "" : value.trim();
    }

    private static int parseIntOrZero(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
