package com.example.ebooklibrary.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.ebooklibrary.R;
import com.example.ebooklibrary.activities.BookDetailActivity;
import com.example.ebooklibrary.adapters.BookAdapter;
import com.example.ebooklibrary.database.entities.BookEntity;
import com.example.ebooklibrary.utils.Constants;
import com.example.ebooklibrary.viewmodel.FavoritesViewModel;
import com.google.android.material.snackbar.Snackbar;

/**
 * Shows the current user's favorite books.
 */
public class FavoritesFragment extends Fragment implements BookAdapter.OnBookActionListener {

    private FavoritesViewModel viewModel;
    private BookAdapter adapter;
    private View emptyState;

    public FavoritesFragment() {
        // Required empty constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater layoutInflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return layoutInflater.inflate(R.layout.fragment_favorites, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(FavoritesViewModel.class);
        adapter = new BookAdapter(this);
        emptyState = view.findViewById(R.id.textEmptyFavorites);

        androidx.recyclerview.widget.RecyclerView recyclerView = view.findViewById(R.id.recyclerFavorites);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);

        viewModel.getFavoriteBooks().observe(getViewLifecycleOwner(), books -> {
            adapter.submitList(books);
            emptyState.setVisibility(books == null || books.isEmpty() ? View.VISIBLE : View.GONE);
        });

        viewModel.getFavoriteBookAssetPaths().observe(getViewLifecycleOwner(), adapter::setFavoriteAssetPaths);

        viewModel.getFavoriteEvents().observe(getViewLifecycleOwner(), event -> {
            if (event == null || event.getContentIfNotHandled() == null) {
                return;
            }
            Snackbar.make(view, event.peek().getMessage(), Snackbar.LENGTH_SHORT).show();
        });
    }

    @Override
    public void onBookClicked(BookEntity book) {
        Intent intent = new Intent(requireContext(), BookDetailActivity.class);
        intent.putExtra(Constants.EXTRA_BOOK_ASSET_PATH, book.getAssetPath());
        startActivity(intent);
    }

    @Override
    public void onFavoriteClicked(BookEntity book) {
        viewModel.toggleFavorite(book.getAssetPath());
    }
}
