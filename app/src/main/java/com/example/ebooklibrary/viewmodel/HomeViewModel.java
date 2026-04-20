package com.example.ebooklibrary.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;

import com.example.ebooklibrary.database.entities.BookEntity;
import com.example.ebooklibrary.model.Event;
import com.example.ebooklibrary.model.OperationResult;
import com.example.ebooklibrary.repository.BookRepository;
import com.example.ebooklibrary.utils.Constants;
import com.example.ebooklibrary.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * ViewModel for the home/library screen.
 */
public class HomeViewModel extends AndroidViewModel {

    private final BookRepository bookRepository;
    private final long currentUserId;
    private final LiveData<List<BookEntity>> allBooks;
    private final LiveData<List<String>> favoriteBookAssetPaths;
    private final MediatorLiveData<List<BookEntity>> filteredBooks = new MediatorLiveData<>();
    private final MediatorLiveData<Event<OperationResult>> favoriteEvents = new MediatorLiveData<>();

    private List<BookEntity> cachedBooks = new ArrayList<>();
    private String searchQuery = "";
    private String selectedGenre = Constants.ALL_GENRES;

    public HomeViewModel(@NonNull Application application) {
        super(application);
        bookRepository = new BookRepository(application);
        currentUserId = new SessionManager(application).getCurrentUserId();
        allBooks = bookRepository.getAllBooks();
        favoriteBookAssetPaths = bookRepository.getFavoriteBookAssetPaths(currentUserId);

        filteredBooks.addSource(allBooks, books -> {
            cachedBooks = books == null ? new ArrayList<>() : books;
            applyFilters();
        });
    }

    public LiveData<List<BookEntity>> getAllBooks() {
        return allBooks;
    }

    public LiveData<List<BookEntity>> getFilteredBooks() {
        return filteredBooks;
    }

    public LiveData<List<String>> getFavoriteBookAssetPaths() {
        return favoriteBookAssetPaths;
    }

    public LiveData<Event<OperationResult>> getFavoriteEvents() {
        return favoriteEvents;
    }

    public void setSearchQuery(String searchQuery) {
        this.searchQuery = searchQuery == null ? "" : searchQuery.trim();
        applyFilters();
    }

    public void setSelectedGenre(String selectedGenre) {
        this.selectedGenre = (selectedGenre == null || selectedGenre.trim().isEmpty())
                ? Constants.ALL_GENRES
                : selectedGenre;
        applyFilters();
    }

    public String getSearchQuery() {
        return searchQuery;
    }

    public String getSelectedGenre() {
        return selectedGenre;
    }

    public void toggleFavorite(String assetPath) {
        bookRepository.toggleFavorite(currentUserId, assetPath, result ->
                favoriteEvents.setValue(new Event<>(result))
        );
    }

    private void applyFilters() {
        List<BookEntity> result = new ArrayList<>();
        String normalizedQuery = searchQuery.toLowerCase(Locale.getDefault());

        for (BookEntity book : cachedBooks) {
            boolean matchesGenre = Constants.ALL_GENRES.equals(selectedGenre)
                    || selectedGenre.equalsIgnoreCase(book.getGenre());

            boolean matchesSearch = normalizedQuery.isEmpty()
                    || book.getTitle().toLowerCase(Locale.getDefault()).contains(normalizedQuery)
                    || book.getAuthor().toLowerCase(Locale.getDefault()).contains(normalizedQuery);

            if (matchesGenre && matchesSearch) {
                result.add(book);
            }
        }

        filteredBooks.setValue(result);
    }
}
