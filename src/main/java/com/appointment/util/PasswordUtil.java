package com.appointment.util;

import org.mindrot.jbcrypt.BCrypt;
import java.util.logging.Logger;

public class PasswordUtil {

    private static final Logger LOGGER = Logger.getLogger(PasswordUtil.class.getName());
    private static final int ROUNDS = 10;

    private PasswordUtil() {}

    public static String hash(String plainPassword) {
        if (plainPassword == null || plainPassword.isEmpty())
            throw new IllegalArgumentException("Password cannot be empty.");
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(ROUNDS));
    }

    public static boolean verify(String plainPassword, String storedHash) {
        if (plainPassword == null || storedHash == null || storedHash.isBlank())
            return false;
        try {
            if (storedHash.startsWith("$2a$") || storedHash.startsWith("$2b$"))
                return BCrypt.checkpw(plainPassword, storedHash);
            if (storedHash.startsWith("SHA256:")) {
                String expected = storedHash.substring(7);
                java.security.MessageDigest md =
                        java.security.MessageDigest.getInstance("SHA-256");
                byte[] hashBytes = md.digest(plainPassword.getBytes("UTF-8"));
                StringBuilder sb = new StringBuilder();
                for (byte b : hashBytes) sb.append(String.format("%02x", b));
                return sb.toString().equals(expected);
            }
            return plainPassword.equals(storedHash);
        } catch (Exception e) {
            LOGGER.severe("Password verification error: " + e.getMessage());
            return false;
        }
    }
}