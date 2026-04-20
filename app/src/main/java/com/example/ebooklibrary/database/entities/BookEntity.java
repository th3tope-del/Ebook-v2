package com.example.ebooklibrary.database.entities;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Local representation of a book discovered from the EPUB assets folder.
 */
@Entity(tableName = "books")
public class BookEntity {

    @PrimaryKey
    @NonNull
    private String assetPath;

    private String title;
    private String author;
    private String genre;
    private String description;
    private float rating;

    @ColumnInfo(typeAffinity = ColumnInfo.BLOB)
    private byte[] coverImage;

    private String language;

    public BookEntity() {
        // Required by Room
    }

    @NonNull
    public String getAssetPath() {
        return assetPath;
    }

    public void setAssetPath(@NonNull String assetPath) {
        this.assetPath = assetPath;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public float getRating() {
        return rating;
    }

    public void setRating(float rating) {
        this.rating = rating;
    }

    public byte[] getCoverImage() {
        return coverImage;
    }

    public void setCoverImage(byte[] coverImage) {
        this.coverImage = coverImage;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }
}
