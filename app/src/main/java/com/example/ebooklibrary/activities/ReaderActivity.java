package com.example.ebooklibrary.activities;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.ebooklibrary.R;
import com.example.ebooklibrary.repository.BookRepository;
import com.example.ebooklibrary.utils.AppExecutors;
import com.example.ebooklibrary.utils.Constants;
import com.example.ebooklibrary.utils.EpubReaderUtils;
import com.example.ebooklibrary.utils.SessionManager;

import java.io.File;
import java.util.List;

/**
 * In-app EPUB reader based on WebView.
 * The EPUB is extracted to cache, its spine is parsed, and chapters can be read with prev/next navigation.
 */
public class ReaderActivity extends AppCompatActivity {

    private ProgressBar progressBar;
    private TextView titleView;
    private TextView chapterIndicatorView;
    private WebView webView;
    private ImageButton previousButton;
    private ImageButton nextButton;

    private List<File> chapterFiles;
    private int currentChapterIndex = 0;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reader);

        progressBar = findViewById(R.id.progressReader);
        titleView = findViewById(R.id.textReaderTitle);
        chapterIndicatorView = findViewById(R.id.textChapterIndicator);
        webView = findViewById(R.id.webViewReader);
        previousButton = findViewById(R.id.buttonPreviousChapter);
        nextButton = findViewById(R.id.buttonNextChapter);

        String assetPath = getIntent().getStringExtra(Constants.EXTRA_BOOK_ASSET_PATH);
        if (assetPath == null) {
            Toast.makeText(this, R.string.book_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setupReaderView();
        loadBook(assetPath);
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void setupReaderView() {
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setBuiltInZoomControls(true);
        settings.setDisplayZoomControls(false);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);
        settings.setAllowFileAccessFromFileURLs(true);
        settings.setAllowUniversalAccessFromFileURLs(true);
        settings.setTextZoom(110);

        webView.setWebChromeClient(new WebChromeClient());
        webView.setBackgroundColor(0x00000000);

        previousButton.setOnClickListener(v -> openPreviousChapter());
        nextButton.setOnClickListener(v -> openNextChapter());
    }

    private void loadBook(String assetPath) {
        progressBar.setVisibility(View.VISIBLE);

        AppExecutors.databaseIO().execute(() -> {
            try {
                long currentUserId = new SessionManager(this).getCurrentUserId();
                new BookRepository(getApplication()).recordReading(currentUserId, assetPath);

                EpubReaderUtils.ParsedEpub parsedEpub = EpubReaderUtils.prepareBook(getApplicationContext(), assetPath);
                chapterFiles = parsedEpub.getChapterFiles();

                AppExecutors.mainThread().execute(() -> {
                    titleView.setText(parsedEpub.getTitle());
                    progressBar.setVisibility(View.GONE);
                    openChapter(0);
                });
            } catch (Exception exception) {
                AppExecutors.mainThread().execute(() -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, R.string.reader_not_available, Toast.LENGTH_SHORT).show();
                    finish();
                });
            }
        });
    }

    private void openChapter(int index) {
        if (chapterFiles == null || chapterFiles.isEmpty()) {
            Toast.makeText(this, R.string.reader_not_available, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        if (index < 0 || index >= chapterFiles.size()) {
            return;
        }

        currentChapterIndex = index;
        File chapterFile = chapterFiles.get(index);
        String chapterUrl = "file://" + chapterFile.getAbsolutePath();
        webView.loadUrl(chapterUrl);

        String indicator = getString(R.string.chapter_indicator, currentChapterIndex + 1, chapterFiles.size());
        chapterIndicatorView.setText(indicator);
        previousButton.setEnabled(currentChapterIndex > 0);
        nextButton.setEnabled(currentChapterIndex < chapterFiles.size() - 1);
    }

    private void openPreviousChapter() {
        if (currentChapterIndex > 0) {
            openChapter(currentChapterIndex - 1);
        }
    }

    private void openNextChapter() {
        if (chapterFiles != null && currentChapterIndex < chapterFiles.size() - 1) {
            openChapter(currentChapterIndex + 1);
        }
    }

    @Override
    public void onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.destroy();
        }
        super.onDestroy();
    }
}
