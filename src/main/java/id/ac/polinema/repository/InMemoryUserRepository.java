package id.ac.polinema.repository;

import id.ac.polinema.PasswordHasher;
import id.ac.polinema.model.User;
import java.util.HashMap;
import java.util.Map;

/** Akun disimpan di memori (tanpa database); password disimpan sebagai hash SHA-256. */
public class InMemoryUserRepository implements UserRepository {

    private final Map<String, User> users = new HashMap<>();

    public InMemoryUserRepository() {
        add(new User("USR-01", "dosen1", "Dr. Andi Wijaya", PasswordHasher.hash("dosen456"), User.Role.DOSEN));
        add(new User("USR-02", "pm1", "Rayhan Jofan", PasswordHasher.hash("pm123"), User.Role.PM));
        add(new User("USR-03", "mhs1", "Rian Pratama", PasswordHasher.hash("mhs123"), User.Role.MAHASISWA));
    }

    private void add(User user) {
        users.put(user.getUsername(), user);
    }

    @Override
    public User findByUsername(String username) {
        return users.get(username);
    }
}
