package com.example.ebooklibrary.utils;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

/**
 * Applies and stores the chosen light/dark mode.
 */
public final class ThemeHelper {

    private ThemeHelper() {
        // Utility class
    }

    public static boolean isDarkModeEnabled(Context context) {
        SharedPreferences preferences = context.getApplicationContext()
                .getSharedPreferences(Constants.THEME_PREFS, Context.MODE_PRIVATE);
        return preferences.getBoolean(Constants.KEY_DARK_MODE, false);
    }

    public static void setDarkModeEnabled(Context context, boolean enabled) {
        SharedPreferences preferences = context.getApplicationContext()
                .getSharedPreferences(Constants.THEME_PREFS, Context.MODE_PRIVATE);
        preferences.edit().putBoolean(Constants.KEY_DARK_MODE, enabled).apply();
        applySavedTheme(context);
    }

    public static void applySavedTheme(Context context) {
        AppCompatDelegate.setDefaultNightMode(
                isDarkModeEnabled(context)
                        ? AppCompatDelegate.MODE_NIGHT_YES
                        : AppCompatDelegate.MODE_NIGHT_NO
        );
    }
}
