package com.example.ebooklibrary.utils;

import android.content.Context;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * File helpers for reading assets and preparing EPUB files for the reader library.
 */
public final class FileUtils {

    private FileUtils() {
        // Utility class
    }

    public static byte[] readAllBytes(InputStream inputStream) throws IOException {
        try (InputStream in = inputStream; ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8 * 1024];
            int bytesRead;
            while ((bytesRead = in.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            return outputStream.toByteArray();
        }
    }

    public static File copyAssetToCache(Context context, String assetPath) throws IOException {
        File cacheDirectory = new File(context.getCacheDir(), "books");
        if (!cacheDirectory.exists()) {
            //noinspection ResultOfMethodCallIgnored
            cacheDirectory.mkdirs();
        }

        String safeName = assetPath.replace("/", "_");
        File destinationFile = new File(cacheDirectory, safeName);

        if (destinationFile.exists() && destinationFile.length() > 0) {
            return destinationFile;
        }

        try (InputStream inputStream = context.getAssets().open(assetPath);
             FileOutputStream outputStream = new FileOutputStream(destinationFile)) {

            byte[] buffer = new byte[8 * 1024];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            outputStream.flush();
        }

        return destinationFile;
    }
}
