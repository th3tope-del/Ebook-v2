package com.example.ebooklibrary.viewmodel;

import android.app.Application;
import android.text.TextUtils;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.example.ebooklibrary.database.entities.BookEntity;
import com.example.ebooklibrary.model.Event;
import com.example.ebooklibrary.model.OperationResult;
import com.example.ebooklibrary.repository.BookRepository;
import com.example.ebooklibrary.utils.SessionManager;

/**
 * ViewModel backing the book detail screen.
 */
public class BookDetailViewModel extends AndroidViewModel {

    private final BookRepository bookRepository;
    private final long currentUserId;
    private final MutableLiveData<String> selectedBookAssetPath = new MutableLiveData<>();
    private final MutableLiveData<Event<OperationResult>> favoriteEvents = new MutableLiveData<>();
    private final LiveData<BookEntity> book;
    private final LiveData<Boolean> favorite;

    public BookDetailViewModel(@NonNull Application application) {
        super(application);
        bookRepository = new BookRepository(application);
        currentUserId = new SessionManager(application).getCurrentUserId();

        book = Transformations.switchMap(selectedBookAssetPath, bookRepository::getBook);
        favorite = Transformations.switchMap(selectedBookAssetPath, path -> bookRepository.isFavorite(currentUserId, path));
    }

    public LiveData<BookEntity> getBook() {
        return book;
    }

    public LiveData<Boolean> isFavorite() {
        return favorite;
    }

    public LiveData<Event<OperationResult>> getFavoriteEvents() {
        return favoriteEvents;
    }

    public void loadBook(String assetPath) {
        if (!TextUtils.equals(selectedBookAssetPath.getValue(), assetPath)) {
            selectedBookAssetPath.setValue(assetPath);
        }
    }

    public void toggleFavorite() {
        String assetPath = selectedBookAssetPath.getValue();
        if (assetPath == null) {
            return;
        }

        bookRepository.toggleFavorite(currentUserId, assetPath, result ->
                favoriteEvents.setValue(new Event<>(result))
        );
    }
}
