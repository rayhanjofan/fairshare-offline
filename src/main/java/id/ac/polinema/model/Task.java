package id.ac.polinema.model;

/**
 * Entitas task milik sebuah kelompok. Semua aturan validasi data ada di sini
 * (enkapsulasi) sehingga objek Task tidak pernah berada dalam keadaan tidak sah.
 */
public class Task {

    private int id; // 0 = belum disimpan
    private String groupId;
    private String title;
    private TaskCategory category;
    private double estimatedHours;
    private String assigneeNim;
    private TaskStatus status;

    /** Task baru (belum punya id, status awal TODO). */
    public Task(String groupId, String title, TaskCategory category,
                double estimatedHours, String assigneeNim) {
        this(0, groupId, title, category, estimatedHours, assigneeNim, TaskStatus.TODO);
    }

    /** Task lengkap, dipakai saat memuat data dari penyimpanan. */
    public Task(int id, String groupId, String title, TaskCategory category,
                double estimatedHours, String assigneeNim, TaskStatus status) {
        this.id = id;
        setGroupId(groupId);
        setTitle(title);
        setCategory(category);
        setEstimatedHours(estimatedHours);
        setAssigneeNim(assigneeNim);
        setStatus(status);
    }

    public int getId() { return id; }
    public String getGroupId() { return groupId; }
    public String getTitle() { return title; }
    public TaskCategory getCategory() { return category; }
    public double getEstimatedHours() { return estimatedHours; }
    public String getAssigneeNim() { return assigneeNim; }
    public TaskStatus getStatus() { return status; }

    public void setId(int id) {
        this.id = id;
    }

    public final void setGroupId(String groupId) {
        if (groupId == null || groupId.isBlank()) {
            throw new IllegalArgumentException("Kelompok wajib diisi.");
        }
        this.groupId = groupId.trim();
    }

    public final void setTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Judul task wajib diisi.");
        }
        this.title = title.trim();
    }

    public final void setCategory(TaskCategory category) {
        if (category == null) {
            throw new IllegalArgumentException("Kategori wajib dipilih.");
        }
        this.category = category;
    }

    public final void setEstimatedHours(double estimatedHours) {
        if (Double.isNaN(estimatedHours) || estimatedHours <= 0) {
            throw new IllegalArgumentException("Estimasi jam harus lebih dari 0.");
        }
        this.estimatedHours = estimatedHours;
    }

    public final void setAssigneeNim(String assigneeNim) {
        if (assigneeNim == null || assigneeNim.isBlank()) {
            throw new IllegalArgumentException("NIM penanggung jawab wajib diisi.");
        }
        this.assigneeNim = assigneeNim.trim();
    }

    public final void setStatus(TaskStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Status wajib diisi.");
        }
        this.status = status;
    }

    /** Memajukan status satu langkah (TODO -> IN_PROGRESS -> DONE). */
    public void advanceStatus() {
        TaskStatus next = status.next();
        if (next == null) {
            throw new IllegalStateException("Task sudah berstatus DONE.");
        }
        this.status = next;
    }

    @Override
    public String toString() {
        return "Task#" + id + "[" + title + ", " + category + ", " + estimatedHours
                + "h, " + assigneeNim + ", " + status + "]";
    }
}
