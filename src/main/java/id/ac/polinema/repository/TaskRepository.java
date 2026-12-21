package id.ac.polinema.repository;

import id.ac.polinema.model.Task;
import java.util.List;

/**
 * Kontrak penyimpanan task.
 */
public interface TaskRepository {

    /** Menyimpan task baru dan mengisi id-nya. */
    void save(Task task);

    /** Memperbarui task yang sudah ada (berdasarkan id). */
    void update(Task task);

    void delete(int id);

    /** @return task dengan id tersebut, atau null jika tidak ada. */
    Task findById(int id);

    /** Seluruh task milik satu kelompok, urut berdasarkan id. */
    List<Task> findByGroup(String groupId);
}
