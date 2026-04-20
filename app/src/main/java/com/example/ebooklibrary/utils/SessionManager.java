package com.example.ebooklibrary.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Stores the currently logged-in user locally.
 */
public class SessionManager {

    private final SharedPreferences preferences;

    public SessionManager(Context context) {
        preferences = context.getApplicationContext()
                .getSharedPreferences(Constants.SESSION_PREFS, Context.MODE_PRIVATE);
    }

    public void saveLoggedInUser(long userId) {
        preferences.edit().putLong(Constants.KEY_CURRENT_USER_ID, userId).apply();
    }

    public long getCurrentUserId() {
        return preferences.getLong(Constants.KEY_CURRENT_USER_ID, -1L);
    }

    public boolean isLoggedIn() {
        return getCurrentUserId() != -1L;
    }

    public void logout() {
        preferences.edit().remove(Constants.KEY_CURRENT_USER_ID).apply();
    }
}
