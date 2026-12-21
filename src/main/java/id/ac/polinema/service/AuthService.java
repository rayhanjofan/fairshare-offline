package id.ac.polinema.service;

import id.ac.polinema.PasswordHasher;
import id.ac.polinema.model.User;
import id.ac.polinema.repository.UserRepository;
import java.util.Objects;
import java.util.UUID;

/** Logika autentikasi dan registrasi mahasiswa; tidak tahu data user di memori atau database. */
public class AuthService implements Authenticator {

    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.userRepository = Objects.requireNonNull(userRepository, "UserRepository must not be null");
    }

    public UserRepository getUserRepository() {
        return userRepository;
    }

    @Override
    public User authenticate(String username, char[] password) {
        if (username == null || username.isBlank() || password == null || password.length == 0) {
            return null;
        }
        User user = userRepository.findByUsername(username.trim());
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

    /**
     * Mendaftarkan akun baru khusus role MAHASISWA dengan validasi duplikasi username
     * dan hashing SHA-256 melalui PasswordHasher.
     */
    public User registerStudent(String username, String fullName, char[] password) {
        String cleanUsername = username == null ? "" : username.trim();
        String cleanFullName = fullName == null ? "" : fullName.trim();

        if (cleanUsername.isEmpty()) {
            throw new IllegalArgumentException("Username wajib diisi.");
        }
        if (cleanUsername.contains(" ")) {
            throw new IllegalArgumentException("Username tidak boleh mengandung spasi.");
        }
        if (cleanFullName.isEmpty()) {
            throw new IllegalArgumentException("Nama lengkap wajib diisi.");
        }
        if (password == null || password.length == 0) {
            throw new IllegalArgumentException("Password wajib diisi.");
        }
        if (userRepository.findByUsername(cleanUsername) != null) {
            throw new IllegalArgumentException("Username '" + cleanUsername + "' sudah terdaftar.");
        }

        String id = "USR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String passwordHash = PasswordHasher.hash(new String(password));
        User student = new User(id, cleanUsername, cleanFullName, passwordHash, User.Role.MAHASISWA);
        userRepository.save(student);
        return student;
    }
}
