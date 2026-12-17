package id.ac.polinema;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Utilitas hashing password menggunakan SHA-256.
 * Catatan: Implementasi ini disederhanakan (tanpa salt/iterasi lambat)
 * khusus untuk latihan praktikum, bukan untuk sistem produksi.
 *
 * @author jopan
 */
public final class PasswordHasher {

    private PasswordHasher() {
    }

    public static String hash(String plainPassword) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(plainPassword.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hashBytes) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Failed to hash password", e);
        }
    }
}
