package id.ac.polinema.repository;

import id.ac.polinema.model.User;

/**
 * Kontrak repository untuk mengakses data pengguna berdasarkan username.
 *
 * @author jopan
 */
public interface UserRepository {

    User findByUsername(String username);
}
