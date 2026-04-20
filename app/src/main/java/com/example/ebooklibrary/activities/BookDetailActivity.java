package com.example.ebooklibrary.activities;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.ebooklibrary.R;
import com.example.ebooklibrary.database.entities.BookEntity;
import com.example.ebooklibrary.utils.Constants;
import com.example.ebooklibrary.viewmodel.BookDetailViewModel;
import com.google.android.material.appbar.MaterialToolbar;

/**
 * Displays the selected book and launches the EPUB reader.
 */
public class BookDetailActivity extends AppCompatActivity {

    private BookDetailViewModel viewModel;
    private String assetPath;

    private ImageView imageDetailCover;
    private TextView textDetailTitle;
    private TextView textDetailAuthor;
    private TextView textDetailGenre;
    private TextView textDetailRating;
    private TextView textDetailDescription;
    private ImageButton buttonFavorite;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_detail);

        assetPath = getIntent().getStringExtra(Constants.EXTRA_BOOK_ASSET_PATH);
        if (assetPath == null) {
            Toast.makeText(this, R.string.book_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        viewModel = new ViewModelProvider(this).get(BookDetailViewModel.class);

        MaterialToolbar toolbar = findViewById(R.id.toolbarDetail);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(view -> getOnBackPressedDispatcher().onBackPressed());

        imageDetailCover = findViewById(R.id.imageDetailCover);
        textDetailTitle = findViewById(R.id.textDetailTitle);
        textDetailAuthor = findViewById(R.id.textDetailAuthor);
        textDetailGenre = findViewById(R.id.textDetailGenre);
        textDetailRating = findViewById(R.id.textDetailRating);
        textDetailDescription = findViewById(R.id.textDetailDescription);
        buttonFavorite = findViewById(R.id.buttonDetailFavorite);

        findViewById(R.id.buttonReadNow).setOnClickListener(view -> {
            Intent intent = new Intent(this, ReaderActivity.class);
            intent.putExtra(Constants.EXTRA_BOOK_ASSET_PATH, assetPath);
            startActivity(intent);
        });

        buttonFavorite.setOnClickListener(view -> viewModel.toggleFavorite());

        observeViewModel();
        viewModel.loadBook(assetPath);
    }

    private void observeViewModel() {
        viewModel.getBook().observe(this, book -> {
            if (book == null) {
                return;
            }
            bindBook(book);
        });

        viewModel.isFavorite().observe(this, isFavorite -> bindFavoriteState(isFavorite != null && isFavorite));

        viewModel.getFavoriteEvents().observe(this, event -> {
            if (event == null || event.getContentIfNotHandled() == null) {
                return;
            }
            Toast.makeText(this, event.peek().getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    private void bindBook(BookEntity book) {
        textDetailTitle.setText(book.getTitle());
        textDetailAuthor.setText(book.getAuthor());
        textDetailGenre.setText(book.getGenre());
        textDetailRating.setText(getString(R.string.rating_format, book.getRating()));
        textDetailDescription.setText(book.getDescription());

        byte[] coverBytes = book.getCoverImage();
        if (coverBytes != null && coverBytes.length > 0) {
            Bitmap bitmap = BitmapFactory.decodeByteArray(coverBytes, 0, coverBytes.length);
            if (bitmap != null) {
                imageDetailCover.setPadding(0, 0, 0, 0);
                imageDetailCover.setBackground(null);
                imageDetailCover.clearColorFilter();
                imageDetailCover.setScaleType(ImageView.ScaleType.CENTER_CROP);
                imageDetailCover.setImageBitmap(bitmap);
                return;
            }
        }

        imageDetailCover.setBackgroundResource(R.drawable.bg_placeholder_cover);
        imageDetailCover.setPadding(20, 20, 20, 20);
        imageDetailCover.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        imageDetailCover.setColorFilter(ContextCompat.getColor(this, R.color.placeholder_icon_color));
        imageDetailCover.setImageResource(R.drawable.ic_book_placeholder);
    }

    private void bindFavoriteState(boolean favorite) {
        buttonFavorite.setImageResource(favorite ? R.drawable.ic_star_filled : R.drawable.ic_star_outline);
        int tint = ContextCompat.getColor(this, favorite ? R.color.blue_primary : R.color.secondary_text_color);
        buttonFavorite.setColorFilter(tint);
    }
}
