package com.example.ebooklibrary;

import android.app.Application;

import com.example.ebooklibrary.utils.AssetSeeder;
import com.example.ebooklibrary.utils.ThemeHelper;

/**
 * Application entry point:
 * 1) applies the stored light/dark theme
 * 2) starts background seeding of EPUB assets into Room
 */
public class EBookLibraryApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        ThemeHelper.applySavedTheme(this);
        AssetSeeder.seedBooksIfNeeded(this);
    }
}
