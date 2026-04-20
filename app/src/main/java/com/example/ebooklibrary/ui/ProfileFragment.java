package com.example.ebooklibrary.ui;

import android.app.AlertDialog;
import android.content.Intent;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.ebooklibrary.R;
import com.example.ebooklibrary.activities.AuthActivity;
import com.example.ebooklibrary.database.entities.UserEntity;
import com.example.ebooklibrary.model.ReadingStats;
import com.example.ebooklibrary.utils.SessionManager;
import com.example.ebooklibrary.utils.ThemeHelper;
import com.example.ebooklibrary.utils.ValidationUtils;
import com.example.ebooklibrary.viewmodel.ProfileViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;

import java.text.DateFormat;
import java.util.Date;

/**
 * Profile tab: account info, stats, theme switch and logout.
 */
public class ProfileFragment extends Fragment {

    private ProfileViewModel viewModel;

    private TextView textUserName;
    private TextView textUserEmail;
    private TextView textSessionsCount;
    private TextView textBooksOpenedCount;
    private TextView textLastBookOpened;
    private SwitchMaterial switchDarkMode;

    public ProfileFragment() {
        super(R.layout.fragment_profile);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (viewModel != null) {
            viewModel.refreshStats();
        }
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(ProfileViewModel.class);

        textUserName = view.findViewById(R.id.textUserName);
        textUserEmail = view.findViewById(R.id.textUserEmail);
        textSessionsCount = view.findViewById(R.id.textSessionsCount);
        textBooksOpenedCount = view.findViewById(R.id.textBooksOpenedCount);
        textLastBookOpened = view.findViewById(R.id.textLastBookOpened);
        switchDarkMode = view.findViewById(R.id.switchDarkMode);

        view.findViewById(R.id.buttonAccountSettings).setOnClickListener(v -> showAccountSettingsDialog());
        view.findViewById(R.id.buttonReadingActivity).setOnClickListener(v -> showReadingActivityDialog());
        view.findViewById(R.id.buttonLogout).setOnClickListener(v -> logout());

        switchDarkMode.setOnCheckedChangeListener(null);
        switchDarkMode.setChecked(ThemeHelper.isDarkModeEnabled(requireContext()));
        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) ->
                ThemeHelper.setDarkModeEnabled(requireContext(), isChecked)
        );

        observeViewModel();
    }

    private void observeViewModel() {
        viewModel.getUser().observe(getViewLifecycleOwner(), user -> {
            if (user == null) {
                return;
            }
            textUserName.setText(user.getName());
            textUserEmail.setText(user.getEmail());
        });

        viewModel.getReadingStats().observe(getViewLifecycleOwner(), this::bindStats);

        viewModel.getProfileEvents().observe(getViewLifecycleOwner(), event -> {
            if (event == null || event.getContentIfNotHandled() == null) {
                return;
            }
            Toast.makeText(requireContext(), event.peek().getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    private void bindStats(ReadingStats stats) {
        if (stats == null) {
            return;
        }

        textSessionsCount.setText(getString(R.string.reading_sessions, stats.getSessionsCount()));
        textBooksOpenedCount.setText(getString(R.string.books_opened, stats.getDistinctBooksCount()));

        String lastBook = TextUtils.isEmpty(stats.getLastBookTitle())
                ? getString(R.string.no_last_book)
                : stats.getLastBookTitle();

        textLastBookOpened.setText(getString(R.string.last_book_opened, lastBook));
    }

    private void showAccountSettingsDialog() {
        UserEntity currentUser = viewModel.getUser().getValue();
        if (currentUser == null) {
            return;
        }

        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_account_settings, null, false);
        TextInputEditText editName = dialogView.findViewById(R.id.editDialogName);
        TextInputEditText editEmail = dialogView.findViewById(R.id.editDialogEmail);

        editName.setText(currentUser.getName());
        editEmail.setText(currentUser.getEmail());

        androidx.appcompat.app.AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.update_name_title)
                .setView(dialogView)
                .setPositiveButton(R.string.save, null)
                .setNegativeButton(R.string.cancel, null)
                .create();

        dialog.setOnShowListener(dialogInterface -> dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {
                    String newName = editName.getText() == null ? "" : editName.getText().toString().trim();
                    if (!ValidationUtils.isValidName(newName)) {
                        Toast.makeText(requireContext(), R.string.error_name_required, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    viewModel.updateName(newName);
                    dialog.dismiss();
                }));

        dialog.show();
    }

    private void showReadingActivityDialog() {
        ReadingStats stats = viewModel.getReadingStats().getValue();
        if (stats == null) {
            stats = new ReadingStats();
        }

        String lastBook = TextUtils.isEmpty(stats.getLastBookTitle())
                ? getString(R.string.no_last_book)
                : stats.getLastBookTitle();

        String lastOpened = stats.getLastOpenedAt() == null
                ? getString(R.string.no_last_book)
                : DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
                .format(new Date(stats.getLastOpenedAt()));

        String message = getString(
                R.string.reading_activity_message,
                stats.getSessionsCount(),
                stats.getDistinctBooksCount(),
                stats.getFavoriteBooksCount(),
                lastBook,
                lastOpened
        );

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.reading_activity)
                .setMessage(message)
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    private void logout() {
        new SessionManager(requireContext()).logout();
        Toast.makeText(requireContext(), R.string.logout_success, Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(requireContext(), AuthActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        requireActivity().finish();
    }
}
