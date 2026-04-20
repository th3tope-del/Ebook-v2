package com.example.ebooklibrary.utils;

import android.content.Context;
import android.content.res.AssetManager;
import android.util.Log;

import com.example.ebooklibrary.R;
import com.example.ebooklibrary.database.AppDatabase;
import com.example.ebooklibrary.database.entities.BookEntity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Loads all EPUB files from assets/books into Room the first time the app runs.
 */
public final class AssetSeeder {

    private static final String TAG = "AssetSeeder";

    private AssetSeeder() {
        // Utility class
    }

    public static void seedBooksIfNeeded(Context context) {
        final Context appContext = context.getApplicationContext();
        AppExecutors.databaseIO().execute(() -> {
            try {
                AppDatabase database = AppDatabase.getInstance(appContext);
                AssetManager assetManager = appContext.getAssets();
                String[] files = assetManager.list(Constants.BOOKS_ASSET_DIR);
                if (files == null || files.length == 0) {
                    Log.w(TAG, "No EPUB files found in assets/books.");
                    return;
                }

                List<String> existingPaths = database.bookDao().getAllAssetPaths();
                Set<String> existingSet = new HashSet<>(existingPaths);
                List<BookEntity> booksToInsert = new ArrayList<>();

                for (String fileName : files) {
                    if (fileName == null || !fileName.toLowerCase(Locale.US).endsWith(".epub")) {
                        continue;
                    }

                    String assetPath = Constants.BOOKS_ASSET_DIR + "/" + fileName;
                    if (existingSet.contains(assetPath)) {
                        continue;
                    }

                    try {
                        booksToInsert.add(EpubMetadataParser.parseBookFromAssets(appContext, assetPath));
                    } catch (Exception exception) {
                        Log.e(TAG, "Failed to parse EPUB metadata for " + assetPath, exception);
                        booksToInsert.add(buildFallbackBook(appContext, assetPath));
                    }
                }

                if (!booksToInsert.isEmpty()) {
                    database.bookDao().insertAll(booksToInsert);
                    Log.d(TAG, "Seeded " + booksToInsert.size() + " books from assets.");
                }
            } catch (Exception exception) {
                Log.e(TAG, "Failed seeding books from assets.", exception);
            }
        });
    }

    private static BookEntity buildFallbackBook(Context context, String assetPath) {
        BookEntity bookEntity = new BookEntity();
        bookEntity.setAssetPath(assetPath);
        bookEntity.setTitle(assetPath.substring(assetPath.lastIndexOf('/') + 1).replace(".epub", ""));
        bookEntity.setAuthor(context.getString(R.string.unknown_author));
        bookEntity.setGenre(context.getString(R.string.unknown_genre));
        bookEntity.setDescription(context.getString(R.string.no_description));
        bookEntity.setRating(4.0f);
        bookEntity.setLanguage("en");
        bookEntity.setCoverImage(null);
        return bookEntity;
    }
}
