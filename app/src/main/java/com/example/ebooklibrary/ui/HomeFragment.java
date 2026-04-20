package com.example.ebooklibrary.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.ebooklibrary.R;
import com.example.ebooklibrary.activities.BookDetailActivity;
import com.example.ebooklibrary.adapters.BookAdapter;
import com.example.ebooklibrary.database.entities.BookEntity;
import com.example.ebooklibrary.utils.Constants;
import com.example.ebooklibrary.viewmodel.HomeViewModel;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

/**
 * Main library screen with search + genre filtering.
 */
public class HomeFragment extends Fragment implements BookAdapter.OnBookActionListener {

    private HomeViewModel viewModel;
    private BookAdapter adapter;

    private SearchView searchView;
    private MaterialAutoCompleteTextView genresDropdown;
    private View progressBooks;
    private View textEmptyBooks;

    public HomeFragment() {
        // Required empty constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater layoutInflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return layoutInflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(HomeViewModel.class);

        searchView = view.findViewById(R.id.searchView);
        genresDropdown = view.findViewById(R.id.autoGenres);
        progressBooks = view.findViewById(R.id.progressBooks);
        textEmptyBooks = view.findViewById(R.id.textEmptyBooks);

        adapter = new BookAdapter(this);

        androidx.recyclerview.widget.RecyclerView recyclerView = view.findViewById(R.id.recyclerBooks);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);

        setupSearch();
        observeViewModel(view);
    }

    private void setupSearch() {
        searchView.setQueryHint(getString(R.string.search_books_hint));
        searchView.setIconifiedByDefault(false);
        searchView.clearFocus();

        if (!TextUtils.isEmpty(viewModel.getSearchQuery())) {
            searchView.setQuery(viewModel.getSearchQuery(), false);
        }

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                viewModel.setSearchQuery(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                viewModel.setSearchQuery(newText);
                return true;
            }
        });
    }

    private void observeViewModel(View rootView) {
        progressBooks.setVisibility(View.VISIBLE);

        viewModel.getAllBooks().observe(getViewLifecycleOwner(), books -> {
            progressBooks.setVisibility(View.GONE);
            updateGenres(books == null ? new ArrayList<>() : books);
        });

        viewModel.getFilteredBooks().observe(getViewLifecycleOwner(), books -> {
            progressBooks.setVisibility(View.GONE);
            adapter.submitList(books);
            textEmptyBooks.setVisibility(books == null || books.isEmpty() ? View.VISIBLE : View.GONE);
        });

        viewModel.getFavoriteBookAssetPaths().observe(getViewLifecycleOwner(), adapter::setFavoriteAssetPaths);

        viewModel.getFavoriteEvents().observe(getViewLifecycleOwner(), event -> {
            if (event == null || event.getContentIfNotHandled() == null) {
                return;
            }
            Snackbar.make(rootView, event.peek().getMessage(), Snackbar.LENGTH_SHORT).show();
        });
    }

    private void updateGenres(List<BookEntity> books) {
        TreeSet<String> genres = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        genres.add(Constants.ALL_GENRES);

        for (BookEntity book : books) {
            if (book != null && !TextUtils.isEmpty(book.getGenre())) {
                genres.add(book.getGenre());
            }
        }

        ArrayAdapter<String> arrayAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_list_item_1,
                new ArrayList<>(genres)
        );

        genresDropdown.setAdapter(arrayAdapter);

        if (TextUtils.isEmpty(viewModel.getSelectedGenre())) {
            viewModel.setSelectedGenre(Constants.ALL_GENRES);
        }

        genresDropdown.setText(viewModel.getSelectedGenre(), false);
        genresDropdown.setOnItemClickListener((adapterView, view, position, id) ->
                viewModel.setSelectedGenre(arrayAdapter.getItem(position))
        );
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
