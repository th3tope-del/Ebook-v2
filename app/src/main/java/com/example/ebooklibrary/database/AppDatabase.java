package com.example.ebooklibrary.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.ebooklibrary.database.dao.BookDao;
import com.example.ebooklibrary.database.dao.FavoriteDao;
import com.example.ebooklibrary.database.dao.ReadingActivityDao;
import com.example.ebooklibrary.database.dao.UserDao;
import com.example.ebooklibrary.database.entities.BookEntity;
import com.example.ebooklibrary.database.entities.FavoriteEntity;
import com.example.ebooklibrary.database.entities.ReadingActivityEntity;
import com.example.ebooklibrary.database.entities.UserEntity;

/**
 * Main Room database for the app.
 */
@Database(
        entities = {
                BookEntity.class,
                UserEntity.class,
                FavoriteEntity.class,
                ReadingActivityEntity.class
        },
        version = 1,
        exportSchema = true
)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase instance;

    public abstract BookDao bookDao();

    public abstract UserDao userDao();

    public abstract FavoriteDao favoriteDao();

    public abstract ReadingActivityDao readingActivityDao();

    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "ebook_library.db"
                            )
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return instance;
    }
}
