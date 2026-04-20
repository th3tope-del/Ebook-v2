package com.example.ebooklibrary.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.ebooklibrary.database.entities.UserEntity;
import com.example.ebooklibrary.model.Event;
import com.example.ebooklibrary.model.OperationResult;
import com.example.ebooklibrary.model.ReadingStats;
import com.example.ebooklibrary.repository.BookRepository;
import com.example.ebooklibrary.repository.UserRepository;
import com.example.ebooklibrary.utils.SessionManager;

import java.util.Objects;

/**
 * ViewModel for the profile tab.
 */
public class ProfileViewModel extends AndroidViewModel {

    private final long currentUserId;
    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final LiveData<UserEntity> user;
    private final MutableLiveData<ReadingStats> readingStats = new MutableLiveData<>(new ReadingStats());
    private final MutableLiveData<Event<OperationResult>> profileEvents = new MutableLiveData<>();

    public ProfileViewModel(@NonNull Application application) {
        super(application);
        currentUserId = new SessionManager(application).getCurrentUserId();
        userRepository = new UserRepository(application);
        bookRepository = new BookRepository(application);
        user = userRepository.getUserLive(currentUserId);
        refreshStats();
    }

    public LiveData<UserEntity> getUser() {
        return user;
    }

    public LiveData<ReadingStats> getReadingStats() {
        return readingStats;
    }

    public LiveData<Event<OperationResult>> getProfileEvents() {
        return profileEvents;
    }

    public void refreshStats() {
        bookRepository.getReadingStats(currentUserId, readingStats::setValue);
    }

    public void updateName(String newName) {
        userRepository.updateUserName(currentUserId, newName, result -> {
            refreshStats();
            profileEvents.setValue(new Event<>(result));
        });
    }

    public long getCurrentUserId() {
        return currentUserId;
    }
}
