package id.ac.polinema;

import id.ac.polinema.model.Task;
import id.ac.polinema.model.TaskCategory;
import id.ac.polinema.model.TaskStatus;
import id.ac.polinema.repository.TaskRepository;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Logika bisnis manajemen task: CRUD, perubahan status, filter, dan ringkasan jam.
 */
public class TaskService {

    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    // ---------- CRUD ----------

    public Task addTask(String groupId, String title, TaskCategory category,
                        double estimatedHours, String assigneeNim) {
        Task task = new Task(groupId, title, category, estimatedHours, assigneeNim); // tervalidasi di Task
        repository.save(task);
        return task;
    }

    public void updateTask(int id, String title, TaskCategory category,
                           double estimatedHours, String assigneeNim) {
        Task task = requireTask(id);
        task.setTitle(title);
        task.setCategory(category);
        task.setEstimatedHours(estimatedHours);
        task.setAssigneeNim(assigneeNim);
        repository.update(task);
    }

    public void deleteTask(int id) {
        requireTask(id);
        repository.delete(id);
    }

    public Task getTask(int id) {
        return requireTask(id);
    }

    public List<Task> getTasks(String groupId) {
        return repository.findByGroup(groupId);
    }

    // ---------- Status progres ----------

    /** Memajukan status satu langkah: TODO -> IN_PROGRESS -> DONE. */
    public Task advanceStatus(int id) {
        Task task = requireTask(id);
        task.advanceStatus();
        repository.update(task);
        return task;
    }

    /** Mengubah status ke target; hanya boleh maju satu langkah. */
    public Task changeStatus(int id, TaskStatus target) {
        Task task = requireTask(id);
        if (!task.getStatus().canMoveTo(target)) {
            throw new IllegalStateException("Perubahan status tidak valid: "
                    + task.getStatus() + " -> " + target);
        }
        task.setStatus(target);
        repository.update(task);
        return task;
    }

    // ---------- Filter & ringkasan ----------

    /** Filter task kelompok; parameter null berarti "semua". */
    public List<Task> filterTasks(String groupId, TaskCategory category, TaskStatus status) {
        List<Task> result = new ArrayList<>();
        for (Task task : repository.findByGroup(groupId)) {
            if (category != null && task.getCategory() != category) {
                continue;
            }
            if (status != null && task.getStatus() != status) {
                continue;
            }
            result.add(task);
        }
        return result;
    }

    /** Total jam rencana per anggota (NIM) dalam satu kelompok, urut NIM. */
    public Map<String, Double> getPlannedHoursPerMember(String groupId) {
        Map<String, Double> summary = new TreeMap<>();
        for (Task task : repository.findByGroup(groupId)) {
            summary.merge(task.getAssigneeNim(), task.getEstimatedHours(), Double::sum);
        }
        return Collections.unmodifiableMap(summary);
    }

    private Task requireTask(int id) {
        Task task = repository.findById(id);
        if (task == null) {
            throw new IllegalArgumentException("Task tidak ditemukan: " + id);
        }
        return task;
    }
}
