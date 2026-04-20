package com.example.ebooklibrary.model;

/**
 * Aggregated reading statistics shown in the profile screen.
 */
public class ReadingStats {

    private int sessionsCount;
    private int distinctBooksCount;
    private int favoriteBooksCount;
    private String lastBookTitle;
    private Long lastOpenedAt;

    public ReadingStats() {
        this.lastBookTitle = "";
        this.lastOpenedAt = null;
    }

    public int getSessionsCount() {
        return sessionsCount;
    }

    public void setSessionsCount(int sessionsCount) {
        this.sessionsCount = sessionsCount;
    }

    public int getDistinctBooksCount() {
        return distinctBooksCount;
    }

    public void setDistinctBooksCount(int distinctBooksCount) {
        this.distinctBooksCount = distinctBooksCount;
    }

    public int getFavoriteBooksCount() {
        return favoriteBooksCount;
    }

    public void setFavoriteBooksCount(int favoriteBooksCount) {
        this.favoriteBooksCount = favoriteBooksCount;
    }

    public String getLastBookTitle() {
        return lastBookTitle;
    }

    public void setLastBookTitle(String lastBookTitle) {
        this.lastBookTitle = lastBookTitle;
    }

    public Long getLastOpenedAt() {
        return lastOpenedAt;
    }

    public void setLastOpenedAt(Long lastOpenedAt) {
        this.lastOpenedAt = lastOpenedAt;
    }
}
