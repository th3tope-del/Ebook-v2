package com.example.ebooklibrary.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.ebooklibrary.database.entities.UserEntity;

/**
 * DAO for the local users table.
 */
@Dao
public interface UserDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    long insert(UserEntity user);

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    UserEntity getUserByEmailSync(String email);

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    LiveData<UserEntity> getUserLive(long userId);

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    UserEntity getUserByIdSync(long userId);

    @Query("UPDATE users SET name = :name WHERE id = :userId")
    void updateName(long userId, String name);
}
