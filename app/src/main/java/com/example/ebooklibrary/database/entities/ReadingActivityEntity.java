package com.example.ebooklibrary.database.entities;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Stores every time a user opens a book.
 */
@Entity(
        tableName = "reading_activity",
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
public class ReadingActivityEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private long userId;

    @NonNull
    private String bookAssetPath;

    private long openedAt;

    public ReadingActivityEntity() {
        // Required by Room
    }

    public ReadingActivityEntity(long userId, @NonNull String bookAssetPath, long openedAt) {
        this.userId = userId;
        this.bookAssetPath = bookAssetPath;
        this.openedAt = openedAt;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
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

    public long getOpenedAt() {
        return openedAt;
    }

    public void setOpenedAt(long openedAt) {
        this.openedAt = openedAt;
    }
}
