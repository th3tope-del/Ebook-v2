package com.example.ebooklibrary.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.ebooklibrary.database.entities.BookEntity;
import com.example.ebooklibrary.model.Event;
import com.example.ebooklibrary.model.OperationResult;
import com.example.ebooklibrary.repository.BookRepository;
import com.example.ebooklibrary.utils.SessionManager;

import java.util.List;

/**
 * ViewModel for the favorites tab.
 */
public class FavoritesViewModel extends AndroidViewModel {

    private final BookRepository bookRepository;
    private final long currentUserId;
    private final LiveData<List<BookEntity>> favoriteBooks;
    private final LiveData<List<String>> favoriteBookAssetPaths;
    private final MutableLiveData<Event<OperationResult>> favoriteEvents = new MutableLiveData<>();

    public FavoritesViewModel(@NonNull Application application) {
        super(application);
        bookRepository = new BookRepository(application);
        currentUserId = new SessionManager(application).getCurrentUserId();
        favoriteBooks = bookRepository.getFavoriteBooks(currentUserId);
        favoriteBookAssetPaths = bookRepository.getFavoriteBookAssetPaths(currentUserId);
    }

    public LiveData<List<BookEntity>> getFavoriteBooks() {
        return favoriteBooks;
    }

    public LiveData<List<String>> getFavoriteBookAssetPaths() {
        return favoriteBookAssetPaths;
    }

    public LiveData<Event<OperationResult>> getFavoriteEvents() {
        return favoriteEvents;
    }

    public void toggleFavorite(String assetPath) {
        bookRepository.toggleFavorite(currentUserId, assetPath, result ->
                favoriteEvents.setValue(new Event<>(result))
        );
    }
}
