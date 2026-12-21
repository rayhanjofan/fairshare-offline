package id.ac.polinema.model;

/**
 * Model data kelompok proyek.
 */
public class Team {

    private final int id;
    private final String className;
    private final String teamName;
    private final String projectTitle;

    public Team(String className, String teamName, String projectTitle) {
        this(0, className, teamName, projectTitle);
    }

    public Team(int id, String className, String teamName, String projectTitle) {
        this.id = id;
        this.className = className;
        this.teamName = teamName;
        this.projectTitle = projectTitle;
    }

    public int getId() {
        return id;
    }

    public String getClassName() {
        return className;
    }

    public String getTeamName() {
        return teamName;
    }

    public String getProjectTitle() {
        return projectTitle;
    }

    @Override
    public String toString() {
        return className + " - " + teamName + " (" + projectTitle + ")";
    }
}
