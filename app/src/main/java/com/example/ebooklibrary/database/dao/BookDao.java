package com.example.ebooklibrary.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.ebooklibrary.database.entities.BookEntity;

import java.util.List;

/**
 * DAO for all book-related queries.
 */
@Dao
public interface BookDao {

    @Query("SELECT * FROM books ORDER BY title ASC")
    LiveData<List<BookEntity>> getAllBooksLive();

    @Query("SELECT * FROM books WHERE assetPath = :assetPath LIMIT 1")
    LiveData<BookEntity> getBookLive(String assetPath);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<BookEntity> books);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(BookEntity book);

    @Query("SELECT assetPath FROM books")
    List<String> getAllAssetPaths();

    @Query("SELECT COUNT(*) FROM books")
    int getBooksCount();
}
