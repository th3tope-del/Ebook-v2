package com.example.ebooklibrary.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.ebooklibrary.model.AuthResult;
import com.example.ebooklibrary.model.Event;
import com.example.ebooklibrary.repository.UserRepository;

/**
 * ViewModel for login/register actions.
 */
public class AuthViewModel extends AndroidViewModel {

    private final UserRepository userRepository;
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<Event<AuthResult>> authResultEvent = new MutableLiveData<>();

    public AuthViewModel(@NonNull Application application) {
        super(application);
        userRepository = new UserRepository(application);
    }

    public LiveData<Boolean> getLoading() {
        return loading;
    }

    public LiveData<Event<AuthResult>> getAuthResultEvent() {
        return authResultEvent;
    }

    public void login(String email, String password) {
        loading.setValue(true);
        userRepository.login(email, password, result -> {
            loading.setValue(false);
            authResultEvent.setValue(new Event<>(result));
        });
    }

    public void register(String email, String password) {
        loading.setValue(true);
        userRepository.register(email, password, result -> {
            loading.setValue(false);
            authResultEvent.setValue(new Event<>(result));
        });
    }
}
