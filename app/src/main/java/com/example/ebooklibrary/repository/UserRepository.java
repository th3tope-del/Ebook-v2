package com.example.ebooklibrary.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.ebooklibrary.R;
import com.example.ebooklibrary.database.AppDatabase;
import com.example.ebooklibrary.database.dao.UserDao;
import com.example.ebooklibrary.database.entities.UserEntity;
import com.example.ebooklibrary.model.AuthResult;
import com.example.ebooklibrary.model.OperationResult;
import com.example.ebooklibrary.utils.AppExecutors;
import com.example.ebooklibrary.utils.PasswordUtils;
import com.example.ebooklibrary.utils.ValidationUtils;

/**
 * Handles local authentication and profile updates.
 */
public class UserRepository {

    private final Application application;
    private final UserDao userDao;

    public UserRepository(Application application) {
        this.application = application;
        this.userDao = AppDatabase.getInstance(application).userDao();
    }

    public void login(String email, String password, RepositoryCallback<AuthResult> callback) {
        AppExecutors.databaseIO().execute(() -> {
            String normalizedEmail = email.trim().toLowerCase();
            UserEntity userEntity = userDao.getUserByEmailSync(normalizedEmail);

            AuthResult result;
            if (userEntity == null || !PasswordUtils.matches(password, userEntity.getPasswordHash())) {
                result = new AuthResult(false, application.getString(R.string.error_generic), -1L);
            } else {
                result = new AuthResult(true, application.getString(R.string.login_success), userEntity.getId());
            }

            AuthResult finalResult = result;
            AppExecutors.mainThread().execute(() -> callback.onComplete(finalResult));
        });
    }

    public void register(String email, String password, RepositoryCallback<AuthResult> callback) {
        AppExecutors.databaseIO().execute(() -> {
            String normalizedEmail = email.trim().toLowerCase();
            UserEntity existingUser = userDao.getUserByEmailSync(normalizedEmail);

            AuthResult result;
            if (existingUser != null) {
                result = new AuthResult(false, "An account with this email already exists.", -1L);
            } else {
                UserEntity userEntity = new UserEntity();
                userEntity.setEmail(normalizedEmail);
                userEntity.setName(ValidationUtils.buildDefaultNameFromEmail(normalizedEmail));
                userEntity.setPasswordHash(PasswordUtils.sha256(password));
                userEntity.setCreatedAt(System.currentTimeMillis());

                long userId = userDao.insert(userEntity);
                result = new AuthResult(true, application.getString(R.string.registration_success), userId);
            }

            AuthResult finalResult = result;
            AppExecutors.mainThread().execute(() -> callback.onComplete(finalResult));
        });
    }

    public LiveData<UserEntity> getUserLive(long userId) {
        return userDao.getUserLive(userId);
    }

    public void updateUserName(long userId, String newName, RepositoryCallback<OperationResult> callback) {
        AppExecutors.databaseIO().execute(() -> {
            userDao.updateName(userId, newName.trim());
            OperationResult result = new OperationResult(true, "Name updated successfully.");
            AppExecutors.mainThread().execute(() -> callback.onComplete(result));
        });
    }

    public UserEntity getUserSync(long userId) {
        return userDao.getUserByIdSync(userId);
    }
}
