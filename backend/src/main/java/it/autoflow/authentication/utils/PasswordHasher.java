package it.autoflow.authentication.utils;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Hashing delle password con BCrypt (salt casuale e costo configurabile).
 * Gli hash SHA-512 creati dalle versioni precedenti sono ancora riconosciuti:
 * al primo login riuscito vengono sostituiti con un hash BCrypt.
 */
public final class PasswordHasher {

    private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder();

    private PasswordHasher() {
    }

    public static String hash(String password) {
        return ENCODER.encode(password);
    }

    public static boolean matches(String password, String hash) {
        if (password == null || hash == null) {
            return false;
        }
        if (isLegacy(hash)) {
            return MessageDigest.isEqual(
                    legacySha512(password).getBytes(StandardCharsets.US_ASCII),
                    hash.getBytes(StandardCharsets.US_ASCII));
        }
        return ENCODER.matches(password, hash);
    }

    /** true se l'hash è nel vecchio formato SHA-512 (128 cifre esadecimali). */
    public static boolean isLegacy(String hash) {
        return hash != null && hash.matches("[0-9a-f]{128}");
    }

    private static String legacySha512(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-512");
            return HexFormat.of().formatHex(md.digest(input.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-512 non disponibile", e);
        }
    }
}
