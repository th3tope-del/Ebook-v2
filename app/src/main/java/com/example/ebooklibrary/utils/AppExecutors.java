package com.example.ebooklibrary.utils;

import android.os.Handler;
import android.os.Looper;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * Centralized executors for database and main-thread work.
 */
public final class AppExecutors {

    private static final Executor DATABASE_IO = Executors.newSingleThreadExecutor();
    private static final Executor MAIN_THREAD = command -> new Handler(Looper.getMainLooper()).post(command);

    private AppExecutors() {
        // No instance
    }

    public static Executor databaseIO() {
        return DATABASE_IO;
    }

    public static Executor mainThread() {
        return MAIN_THREAD;
    }
}
