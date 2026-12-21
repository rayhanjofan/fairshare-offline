package id.ac.polinema.model;

/**
 * Model ringan entitas Task/Milestone untuk relasi kontribusi dan integrasi modul task.
 *
 * @author jopan
 */
public class Task {

    private String taskId;
    private String teamId;
    private String title;
    private String category;
    private double estimatedHours;
    private String assigneeNim;
    private String status;

    public Task(
            String taskId,
            String teamId,
            String title,
            String category,
            double estimatedHours,
            String assigneeNim,
            String status
    ) {
        this.taskId = taskId == null ? "" : taskId.trim();
        this.teamId = teamId == null ? "" : teamId.trim();
        this.title = title == null ? "" : title.trim();
        this.category = category == null ? "" : category.trim();
        this.estimatedHours = estimatedHours;
        this.assigneeNim = assigneeNim == null ? "" : assigneeNim.trim();
        this.status = status == null ? "" : status.trim();
    }

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId == null ? "" : taskId.trim();
    }

    public String getTeamId() {
        return teamId;
    }

    public void setTeamId(String teamId) {
        this.teamId = teamId == null ? "" : teamId.trim();
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title == null ? "" : title.trim();
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category == null ? "" : category.trim();
    }

    public double getEstimatedHours() {
        return estimatedHours;
    }

    public void setEstimatedHours(double estimatedHours) {
        this.estimatedHours = estimatedHours;
    }

    public String getAssigneeNim() {
        return assigneeNim;
    }

    public void setAssigneeNim(String assigneeNim) {
        this.assigneeNim = assigneeNim == null ? "" : assigneeNim.trim();
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status == null ? "" : status.trim();
    }

    @Override
    public String toString() {
        return title + " [" + category + "]";
    }
}
