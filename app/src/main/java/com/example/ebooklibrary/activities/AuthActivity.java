package com.example.ebooklibrary.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.ebooklibrary.R;
import com.example.ebooklibrary.model.AuthResult;
import com.example.ebooklibrary.utils.SessionManager;
import com.example.ebooklibrary.utils.ValidationUtils;
import com.example.ebooklibrary.viewmodel.AuthViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Login/register screen backed by a local Room user table.
 */
public class AuthActivity extends AppCompatActivity {

    private AuthViewModel viewModel;

    private TextInputLayout inputEmailLayout;
    private TextInputLayout inputPasswordLayout;
    private EditText editEmail;
    private EditText editPassword;
    private MaterialButton buttonLogin;
    private MaterialButton buttonRegister;
    private ProgressBar progressAuth;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SessionManager sessionManager = new SessionManager(this);
        if (sessionManager.isLoggedIn()) {
            openMainAndFinish();
            return;
        }

        setContentView(R.layout.activity_auth);

        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        inputEmailLayout = findViewById(R.id.inputEmailLayout);
        inputPasswordLayout = findViewById(R.id.inputPasswordLayout);
        editEmail = findViewById(R.id.editEmail);
        editPassword = findViewById(R.id.editPassword);
        buttonLogin = findViewById(R.id.buttonLogin);
        buttonRegister = findViewById(R.id.buttonRegister);
        progressAuth = findViewById(R.id.progressAuth);

        buttonLogin.setOnClickListener(view -> {
            if (validateInputs()) {
                viewModel.login(
                        editEmail.getText().toString().trim(),
                        editPassword.getText().toString().trim()
                );
            }
        });

        buttonRegister.setOnClickListener(view -> {
            if (validateInputs()) {
                viewModel.register(
                        editEmail.getText().toString().trim(),
                        editPassword.getText().toString().trim()
                );
            }
        });

        observeViewModel();
    }

    private void observeViewModel() {
        viewModel.getLoading().observe(this, isLoading -> {
            boolean loading = isLoading != null && isLoading;
            progressAuth.setVisibility(loading ? View.VISIBLE : View.GONE);
            buttonLogin.setEnabled(!loading);
            buttonRegister.setEnabled(!loading);
        });

        viewModel.getAuthResultEvent().observe(this, event -> {
            if (event == null) {
                return;
            }

            AuthResult result = event.getContentIfNotHandled();
            if (result == null) {
                return;
            }

            Toast.makeText(this, result.getMessage(), Toast.LENGTH_SHORT).show();
            if (result.isSuccess()) {
                new SessionManager(this).saveLoggedInUser(result.getUserId());
                openMainAndFinish();
            }
        });
    }

    private boolean validateInputs() {
        inputEmailLayout.setError(null);
        inputPasswordLayout.setError(null);

        String email = editEmail.getText() == null ? "" : editEmail.getText().toString().trim();
        String password = editPassword.getText() == null ? "" : editPassword.getText().toString().trim();

        boolean valid = true;

        if (!ValidationUtils.isValidEmail(email)) {
            inputEmailLayout.setError(getString(R.string.error_email_required));
            valid = false;
        }

        if (!ValidationUtils.isValidPassword(password)) {
            inputPasswordLayout.setError(getString(R.string.error_password_required));
            valid = false;
        }

        return valid;
    }

    private void openMainAndFinish() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
