package hmteams.business.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;

// Passwords are stored as a random salt (32 hex characters) plus SHA-256(salt + password) (64 hex characters),
// which fit the password_salt CHAR(32) and password_hash CHAR(64) columns.
public final class PasswordUtil {
    private PasswordUtil() {}
    private static final SecureRandom RANDOM = new SecureRandom();

    public static String newSalt() {
        byte[] b = new byte[16]; RANDOM.nextBytes(b); return hex(b);
    }
    public static String hash(String salt, String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return hex(md.digest((salt + password).getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) { throw new IllegalStateException(e); }
    }
    public static boolean matches(String salt, String expectedHash, String entered) {
        return MessageDigest.isEqual(hash(salt, entered).getBytes(StandardCharsets.UTF_8),
                expectedHash.getBytes(StandardCharsets.UTF_8));
    }
    private static String hex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte x : bytes) sb.append(String.format("%02x", x));
        return sb.toString();
    }
}
