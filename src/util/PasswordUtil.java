package util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

/**
 * Utility class for password hashing using SHA-256.
 */
public class PasswordUtil {

    /**
     * Hashes a password using SHA-256 algorithm.
     * 
     * @param password The plain text password to hash
     * @return The hashed password as a Base64 encoded string
     */
    public static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }

    /**
     * Verifies a password against a stored hash.
     * 
     * @param password    The plain text password to verify
     * @param storedHash  The stored hash to compare against
     * @return true if the password matches, false otherwise
     */
    public static boolean verifyPassword(String password, String storedHash) {
        if (password == null || storedHash == null) {
            return false;
        }
        String hashedInput = hashPassword(password);
        return hashedInput.equals(storedHash);
    }

    /**
     * Validates password requirements.
     * 
     * @param password The password to validate
     * @return Error message if invalid, null if valid
     */
    public static String validatePassword(String password) {
        if (password == null || password.trim().isEmpty()) {
            return "La contrasena no puede estar vacia";
        }
        if (password.length() < 4) {
            return "La contrasena debe tener al menos 4 caracteres";
        }
        return null;
    }

    /**
     * Validates username requirements.
     * 
     * @param username The username to validate
     * @return Error message if invalid, null if valid
     */
    public static String validateUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return "El nombre de usuario no puede estar vacio";
        }
        if (username.length() < 3) {
            return "El nombre de usuario debe tener al menos 3 caracteres";
        }
        if (username.length() > 20) {
            return "El nombre de usuario no puede exceder 20 caracteres";
        }
        if (!username.matches("^[a-zA-Z0-9_]+$")) {
            return "Solo se permiten letras, numeros y guiones bajos";
        }
        return null;
    }
}

