package com.example.ebooklibrary.repository;

/**
 * Generic callback for repository operations performed off the main thread.
 *
 * @param <T> result type
 */
public interface RepositoryCallback<T> {
    void onComplete(T result);
}
