package id.ac.polinema.repository;

import id.ac.polinema.model.Task;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Implementasi TaskRepository di memori (untuk pengujian / tanpa database).
 */
public class InMemoryTaskRepository implements TaskRepository {

    private final Map<Integer, Task> store = new TreeMap<>();
    private int nextId = 1;

    @Override
    public void save(Task task) {
        task.setId(nextId++);
        store.put(task.getId(), task);
    }

    @Override
    public void update(Task task) {
        if (!store.containsKey(task.getId())) {
            throw new IllegalArgumentException("Task tidak ditemukan: " + task.getId());
        }
        store.put(task.getId(), task);
    }

    @Override
    public void delete(int id) {
        store.remove(id);
    }

    @Override
    public Task findById(int id) {
        return store.get(id);
    }

    @Override
    public List<Task> findByGroup(String groupId) {
        List<Task> result = new ArrayList<>();
        for (Task task : store.values()) {
            if (task.getGroupId().equals(groupId)) {
                result.add(task);
            }
        }
        return result;
    }
}
