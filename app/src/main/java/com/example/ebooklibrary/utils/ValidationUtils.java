package com.example.ebooklibrary.utils;

import android.text.TextUtils;
import android.util.Patterns;

import java.util.Locale;

/**
 * Simple validation helpers used by the authentication and profile screens.
 */
public final class ValidationUtils {

    private ValidationUtils() {
        // Utility class
    }

    public static boolean isValidEmail(String email) {
        return !TextUtils.isEmpty(email) && Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches();
    }

    public static boolean isValidPassword(String password) {
        return !TextUtils.isEmpty(password) && password.trim().length() >= 6;
    }

    public static boolean isValidName(String name) {
        return !TextUtils.isEmpty(name) && name.trim().length() >= 2;
    }

    public static String buildDefaultNameFromEmail(String email) {
        if (TextUtils.isEmpty(email)) {
            return "Reader";
        }

        String localPart = email.split("@")[0]
                .replace(".", " ")
                .replace("_", " ")
                .replace("-", " ")
                .trim();

        if (localPart.isEmpty()) {
            return "Reader";
        }

        String[] parts = localPart.split("\\s+");
        StringBuilder builder = new StringBuilder();
        for (String part : parts) {
            if (part.isEmpty()) {
                continue;
            }
            builder.append(part.substring(0, 1).toUpperCase(Locale.getDefault()));
            if (part.length() > 1) {
                builder.append(part.substring(1).toLowerCase(Locale.getDefault()));
            }
            builder.append(' ');
        }

        return builder.toString().trim();
    }
}
