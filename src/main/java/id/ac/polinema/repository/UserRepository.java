package id.ac.polinema.repository;

import id.ac.polinema.model.User;
import java.util.List;

/**
 * Kontrak repository untuk manajemen dan pencarian data pengguna.
 *
 * @author jopan
 */
public interface UserRepository {

    void save(User user);

    User findByUsername(String username);

    List<User> findAll();
}
