package com.example.ebooklibrary.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.RoomWarnings;
import androidx.room.Transaction;

import com.example.ebooklibrary.database.entities.BookEntity;
import com.example.ebooklibrary.database.entities.FavoriteEntity;

import java.util.List;

/**
 * DAO for favorite books.
 */
@Dao
public interface FavoriteDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    long insert(FavoriteEntity entity);

    @Query("DELETE FROM favorites WHERE userId = :userId AND bookAssetPath = :bookAssetPath")
    void delete(long userId, String bookAssetPath);

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE userId = :userId AND bookAssetPath = :bookAssetPath)")
    LiveData<Boolean> isFavoriteLive(long userId, String bookAssetPath);

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE userId = :userId AND bookAssetPath = :bookAssetPath)")
    boolean isFavoriteSync(long userId, String bookAssetPath);

    @Query("SELECT bookAssetPath FROM favorites WHERE userId = :userId")
    LiveData<List<String>> getFavoriteBookAssetPathsLive(long userId);

    @SuppressWarnings(RoomWarnings.CURSOR_MISMATCH)
    @Transaction
    @Query("SELECT books.* FROM books INNER JOIN favorites ON books.assetPath = favorites.bookAssetPath WHERE favorites.userId = :userId ORDER BY favorites.createdAt DESC")
    LiveData<List<BookEntity>> getFavoriteBooksLive(long userId);

    @Query("SELECT COUNT(*) FROM favorites WHERE userId = :userId")
    int getFavoriteCount(long userId);
}
