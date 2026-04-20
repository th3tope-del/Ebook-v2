package com.example.ebooklibrary.database.entities;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;

/**
 * Join table mapping user favorites to book asset paths.
 */
@Entity(
        tableName = "favorites",
        primaryKeys = {"userId", "bookAssetPath"},
        foreignKeys = {
                @ForeignKey(
                        entity = UserEntity.class,
                        parentColumns = "id",
                        childColumns = "userId",
                        onDelete = ForeignKey.CASCADE
                ),
                @ForeignKey(
                        entity = BookEntity.class,
                        parentColumns = "assetPath",
                        childColumns = "bookAssetPath",
                        onDelete = ForeignKey.CASCADE
                )
        },
        indices = {
                @Index("userId"),
                @Index("bookAssetPath")
        }
)
public class FavoriteEntity {

    private long userId;

    @NonNull
    private String bookAssetPath;

    private long createdAt;

    public FavoriteEntity() {
        // Required by Room
    }

    public FavoriteEntity(long userId, @NonNull String bookAssetPath, long createdAt) {
        this.userId = userId;
        this.bookAssetPath = bookAssetPath;
        this.createdAt = createdAt;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    @NonNull
    public String getBookAssetPath() {
        return bookAssetPath;
    }

    public void setBookAssetPath(@NonNull String bookAssetPath) {
        this.bookAssetPath = bookAssetPath;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}
