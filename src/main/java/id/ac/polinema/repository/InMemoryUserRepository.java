package id.ac.polinema.repository;

import id.ac.polinema.PasswordHasher;
import id.ac.polinema.model.User;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Akun disimpan di memori (tanpa database); password disimpan sebagai hash SHA-256. */
public class InMemoryUserRepository implements UserRepository {

    private final Map<String, User> users = new LinkedHashMap<>();

    public InMemoryUserRepository() {
        save(new User("USR-01", "dosen", "Dr. Andi Wijaya", PasswordHasher.hash("dosen123"), User.Role.DOSEN));
        save(new User("USR-02", "jofan", "Rayhan Jofan Halim", PasswordHasher.hash("pm123"), User.Role.PM));
        save(new User("USR-03", "mhs1", "Budi Santoso", PasswordHasher.hash("mhs123"), User.Role.MAHASISWA));
        save(new User("USR-04", "dosen1", "Dr. Andi Wijaya", PasswordHasher.hash("dosen456"), User.Role.DOSEN));
        save(new User("USR-05", "pm1", "Rayhan Jofan", PasswordHasher.hash("pm123"), User.Role.PM));
    }

    @Override
    public void save(User user) {
        Objects.requireNonNull(user, "User must not be null");
        if (user.getUsername().isBlank()) {
            throw new IllegalArgumentException("Username wajib diisi.");
        }
        users.put(user.getUsername(), user);
    }

    @Override
    public User findByUsername(String username) {
        if (username == null || username.isBlank()) {
            return null;
        }
        return users.get(username.trim());
    }

    @Override
    public List<User> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(users.values()));
    }
}
