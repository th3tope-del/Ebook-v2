package com.example.ebooklibrary.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.ebooklibrary.database.entities.ReadingActivityEntity;

/**
 * DAO for book reading activity records.
 */
@Dao
public interface ReadingActivityDao {

    @Insert
    long insert(ReadingActivityEntity entity);

    @Query("SELECT COUNT(*) FROM reading_activity WHERE userId = :userId")
    int getReadingSessionsCount(long userId);

    @Query("SELECT COUNT(DISTINCT bookAssetPath) FROM reading_activity WHERE userId = :userId")
    int getDistinctBooksReadCount(long userId);

    @Query("SELECT books.title FROM books INNER JOIN reading_activity ON books.assetPath = reading_activity.bookAssetPath WHERE reading_activity.userId = :userId ORDER BY reading_activity.openedAt DESC LIMIT 1")
    String getLastOpenedBookTitle(long userId);

    @Query("SELECT openedAt FROM reading_activity WHERE userId = :userId ORDER BY openedAt DESC LIMIT 1")
    Long getLastOpenedAt(long userId);
}
