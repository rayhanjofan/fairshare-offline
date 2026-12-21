package id.ac.polinema.model;

/**
 * Model ringan entitas Tim untuk relasi kontribusi dan integrasi modul tim.
 *
 * @author jopan
 */
public class Team {

    private String teamId;
    private String className;
    private String teamName;
    private String projectTitle;

    public Team(String teamId, String className, String teamName, String projectTitle) {
        this.teamId = teamId == null ? "" : teamId.trim();
        this.className = className == null ? "" : className.trim();
        this.teamName = teamName == null ? "" : teamName.trim();
        this.projectTitle = projectTitle == null ? "" : projectTitle.trim();
    }

    public String getTeamId() {
        return teamId;
    }

    public void setTeamId(String teamId) {
        this.teamId = teamId == null ? "" : teamId.trim();
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className == null ? "" : className.trim();
    }

    public String getTeamName() {
        return teamName;
    }

    public void setTeamName(String teamName) {
        this.teamName = teamName == null ? "" : teamName.trim();
    }

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle == null ? "" : projectTitle.trim();
    }

    @Override
    public String toString() {
        return teamName + " (" + className + ") - " + projectTitle;
    }
}
