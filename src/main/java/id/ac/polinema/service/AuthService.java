package id.ac.polinema.service;

import id.ac.polinema.PasswordHasher;
import id.ac.polinema.model.User;
import id.ac.polinema.repository.UserRepository;
import java.util.Objects;

/** Logika login; tidak tahu data user di memori atau database. */
public class AuthService implements Authenticator {

    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.userRepository = Objects.requireNonNull(userRepository);
    }

    @Override
    public User authenticate(String username, char[] password) {
        User user = userRepository.findByUsername(username);
        if (user == null || !user.getPasswordHash().equals(PasswordHasher.hash(new String(password)))) {
            return null;
        }
        return user;
    }

    @Override
    public User authenticate(String username, char[] password, User.Role role) {
        User user = authenticate(username, password);
        return user != null && user.getRole() == role ? user : null;
    }
}
