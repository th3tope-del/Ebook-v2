package com.example.ebooklibrary.adapters;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ebooklibrary.R;
import com.example.ebooklibrary.database.entities.BookEntity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Shared RecyclerView adapter used by the home and favorites tabs.
 */
public class BookAdapter extends RecyclerView.Adapter<BookAdapter.BookViewHolder> {

    public interface OnBookActionListener {
        void onBookClicked(BookEntity book);
        void onFavoriteClicked(BookEntity book);
    }

    private final OnBookActionListener listener;
    private final List<BookEntity> books = new ArrayList<>();
    private final Set<String> favoriteAssetPaths = new HashSet<>();

    public BookAdapter(OnBookActionListener listener) {
        this.listener = listener;
    }

    public void submitList(List<BookEntity> newBooks) {
        books.clear();
        if (newBooks != null) {
            books.addAll(newBooks);
        }
        notifyDataSetChanged();
    }

    public void setFavoriteAssetPaths(List<String> assetPaths) {
        favoriteAssetPaths.clear();
        if (assetPaths != null) {
            favoriteAssetPaths.addAll(assetPaths);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BookViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_book, parent, false);
        return new BookViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull BookViewHolder holder, int position) {
        BookEntity book = books.get(position);
        boolean isFavorite = favoriteAssetPaths.contains(book.getAssetPath());

        holder.textTitle.setText(book.getTitle());
        holder.textAuthor.setText(book.getAuthor());
        holder.textGenre.setText(book.getGenre());

        bindCover(holder.imageCover, book);
        bindFavoriteIcon(holder.buttonFavorite, isFavorite);

        holder.itemView.setOnClickListener(view -> listener.onBookClicked(book));
        holder.buttonFavorite.setOnClickListener(view -> listener.onFavoriteClicked(book));
    }

    @Override
    public int getItemCount() {
        return books.size();
    }

    private void bindFavoriteIcon(ImageButton buttonFavorite, boolean isFavorite) {
        buttonFavorite.setImageResource(isFavorite ? R.drawable.ic_star_filled : R.drawable.ic_star_outline);
        int tint = ContextCompat.getColor(
                buttonFavorite.getContext(),
                isFavorite ? R.color.blue_primary : R.color.secondary_text_color
        );
        buttonFavorite.setColorFilter(tint);
    }

    private void bindCover(ImageView imageView, BookEntity book) {
        byte[] coverBytes = book.getCoverImage();
        if (coverBytes != null && coverBytes.length > 0) {
            Bitmap bitmap = BitmapFactory.decodeByteArray(coverBytes, 0, coverBytes.length);
            if (bitmap != null) {
                imageView.setPadding(0, 0, 0, 0);
                imageView.setBackground(null);
                imageView.clearColorFilter();
                imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
                imageView.setImageBitmap(bitmap);
                return;
            }
        }

        imageView.setBackgroundResource(R.drawable.bg_placeholder_cover);
        imageView.setPadding(14, 14, 14, 14);
        imageView.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        imageView.setColorFilter(ContextCompat.getColor(imageView.getContext(), R.color.placeholder_icon_color));
        imageView.setImageResource(R.drawable.ic_book_placeholder);
    }

    static class BookViewHolder extends RecyclerView.ViewHolder {

        private final ImageView imageCover;
        private final ImageButton buttonFavorite;
        private final TextView textTitle;
        private final TextView textAuthor;
        private final TextView textGenre;

        BookViewHolder(@NonNull View itemView) {
            super(itemView);
            imageCover = itemView.findViewById(R.id.imageCover);
            buttonFavorite = itemView.findViewById(R.id.buttonFavorite);
            textTitle = itemView.findViewById(R.id.textTitle);
            textAuthor = itemView.findViewById(R.id.textAuthor);
            textGenre = itemView.findViewById(R.id.textGenre);
        }
    }
}
