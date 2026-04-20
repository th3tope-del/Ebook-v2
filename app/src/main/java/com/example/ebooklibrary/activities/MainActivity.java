package com.example.ebooklibrary.activities;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.IdRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.ebooklibrary.R;
import com.example.ebooklibrary.ui.FavoritesFragment;
import com.example.ebooklibrary.ui.HomeFragment;
import com.example.ebooklibrary.ui.ProfileFragment;
import com.example.ebooklibrary.utils.SessionManager;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * Hosts the three bottom navigation tabs.
 */
public class MainActivity extends AppCompatActivity {

    private static final String KEY_SELECTED_ITEM = "selected_item";

    private MaterialToolbar toolbar;
    private BottomNavigationView bottomNavigationView;
    private int selectedItemId = R.id.menu_home;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!new SessionManager(this).isLoggedIn()) {
            Intent intent = new Intent(this, AuthActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }

        setContentView(R.layout.activity_main);

        toolbar = findViewById(R.id.toolbar);
        bottomNavigationView = findViewById(R.id.bottomNavigation);
        setSupportActionBar(toolbar);

        if (savedInstanceState != null) {
            selectedItemId = savedInstanceState.getInt(KEY_SELECTED_ITEM, R.id.menu_home);
        }

        bottomNavigationView.setOnItemSelectedListener(item -> {
            selectedItemId = item.getItemId();
            openDestination(selectedItemId);
            return true;
        });

        bottomNavigationView.setSelectedItemId(selectedItemId);
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_SELECTED_ITEM, selectedItemId);
    }

    private void openDestination(@IdRes int itemId) {
        Fragment fragment;
        int titleRes;

        if (itemId == R.id.menu_favorites) {
            fragment = new FavoritesFragment();
            titleRes = R.string.favorites;
        } else if (itemId == R.id.menu_profile) {
            fragment = new ProfileFragment();
            titleRes = R.string.profile;
        } else {
            fragment = new HomeFragment();
            titleRes = R.string.home;
        }

        toolbar.setTitle(titleRes);
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }
}
