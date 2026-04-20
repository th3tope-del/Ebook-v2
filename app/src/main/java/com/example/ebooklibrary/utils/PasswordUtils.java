package com.example.ebooklibrary.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * Lightweight SHA-256 hashing for locally stored passwords.
 * This is sufficient for a demo/local-only project but can be upgraded later.
 */
public final class PasswordUtils {

    private PasswordUtils() {
        // Utility class
    }

    public static String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashed = digest.digest(value.getBytes(StandardCharsets.UTF_8));

            StringBuilder builder = new StringBuilder();
            for (byte singleByte : hashed) {
                builder.append(String.format("%02x", singleByte));
            }
            return builder.toString();
        } catch (Exception exception) {
            throw new RuntimeException("Unable to hash password.", exception);
        }
    }

    public static boolean matches(String rawPassword, String hash) {
        return sha256(rawPassword).equals(hash);
    }
}
