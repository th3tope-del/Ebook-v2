package com.example.ebooklibrary.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.ebooklibrary.R;
import com.example.ebooklibrary.database.AppDatabase;
import com.example.ebooklibrary.database.dao.BookDao;
import com.example.ebooklibrary.database.dao.FavoriteDao;
import com.example.ebooklibrary.database.dao.ReadingActivityDao;
import com.example.ebooklibrary.database.entities.BookEntity;
import com.example.ebooklibrary.database.entities.FavoriteEntity;
import com.example.ebooklibrary.database.entities.ReadingActivityEntity;
import com.example.ebooklibrary.model.OperationResult;
import com.example.ebooklibrary.model.ReadingStats;
import com.example.ebooklibrary.utils.AppExecutors;

import java.util.List;

/**
 * Repository for books, favorites and reading statistics.
 */
public class BookRepository {

    private final Application application;
    private final BookDao bookDao;
    private final FavoriteDao favoriteDao;
    private final ReadingActivityDao readingActivityDao;

    public BookRepository(Application application) {
        this.application = application;
        AppDatabase database = AppDatabase.getInstance(application);
        this.bookDao = database.bookDao();
        this.favoriteDao = database.favoriteDao();
        this.readingActivityDao = database.readingActivityDao();
    }

    public LiveData<List<BookEntity>> getAllBooks() {
        return bookDao.getAllBooksLive();
    }

    public LiveData<BookEntity> getBook(String assetPath) {
        return bookDao.getBookLive(assetPath);
    }

    public LiveData<List<String>> getFavoriteBookAssetPaths(long userId) {
        return favoriteDao.getFavoriteBookAssetPathsLive(userId);
    }

    public LiveData<List<BookEntity>> getFavoriteBooks(long userId) {
        return favoriteDao.getFavoriteBooksLive(userId);
    }

    public LiveData<Boolean> isFavorite(long userId, String assetPath) {
        return favoriteDao.isFavoriteLive(userId, assetPath);
    }

    public void toggleFavorite(long userId, String assetPath, RepositoryCallback<OperationResult> callback) {
        AppExecutors.databaseIO().execute(() -> {
            boolean alreadyFavorite = favoriteDao.isFavoriteSync(userId, assetPath);
            if (alreadyFavorite) {
                favoriteDao.delete(userId, assetPath);
            } else {
                favoriteDao.insert(new FavoriteEntity(userId, assetPath, System.currentTimeMillis()));
            }

            String message = application.getString(
                    alreadyFavorite ? R.string.favorite_removed : R.string.favorite_added
            );

            OperationResult result = new OperationResult(true, message);
            AppExecutors.mainThread().execute(() -> callback.onComplete(result));
        });
    }

    public void recordReading(long userId, String assetPath) {
        AppExecutors.databaseIO().execute(() ->
                readingActivityDao.insert(new ReadingActivityEntity(
                        userId,
                        assetPath,
                        System.currentTimeMillis()
                ))
        );
    }

    public void getReadingStats(long userId, RepositoryCallback<ReadingStats> callback) {
        AppExecutors.databaseIO().execute(() -> {
            ReadingStats stats = new ReadingStats();
            stats.setSessionsCount(readingActivityDao.getReadingSessionsCount(userId));
            stats.setDistinctBooksCount(readingActivityDao.getDistinctBooksReadCount(userId));
            stats.setFavoriteBooksCount(favoriteDao.getFavoriteCount(userId));
            stats.setLastBookTitle(readingActivityDao.getLastOpenedBookTitle(userId));
            stats.setLastOpenedAt(readingActivityDao.getLastOpenedAt(userId));

            AppExecutors.mainThread().execute(() -> callback.onComplete(stats));
        });
    }
}
