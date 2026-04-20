package com.example.ebooklibrary.utils;

import android.content.Context;
import android.text.TextUtils;

import androidx.annotation.NonNull;

import com.example.ebooklibrary.R;
import com.example.ebooklibrary.database.entities.BookEntity;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.ArrayDeque;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import javax.xml.parsers.DocumentBuilderFactory;

/**
 * Reads a .epub file directly from assets and extracts the fields required by the app.
 * No external metadata parser is required for the catalog layer.
 */
public final class EpubMetadataParser {

    private EpubMetadataParser() {
        // Utility class
    }

    public static BookEntity parseBookFromAssets(@NonNull Context context, @NonNull String assetPath) throws Exception {
        byte[] epubBytes;
        try (InputStream inputStream = context.getAssets().open(assetPath)) {
            epubBytes = FileUtils.readAllBytes(inputStream);
        }

        String opfPath = getOpfPath(epubBytes);
        if (TextUtils.isEmpty(opfPath)) {
            throw new IllegalStateException("Unable to locate OPF package file in EPUB: " + assetPath);
        }

        byte[] opfBytes = getZipEntryBytes(epubBytes, opfPath);
        if (opfBytes == null) {
            throw new IllegalStateException("Unable to read OPF package file in EPUB: " + assetPath);
        }

        Document document = parseXml(opfBytes);

        String title = firstNonEmpty(
                getFirstTagText(document, "dc:title"),
                getFirstTagText(document, "title"),
                getFallbackTitleFromAssetPath(assetPath)
        );

        String author = firstNonEmpty(
                getFirstTagText(document, "dc:creator"),
                getFirstTagText(document, "creator"),
                context.getString(R.string.unknown_author)
        );

        String genre = firstNonEmpty(
                getFirstTagText(document, "dc:subject"),
                getFirstTagText(document, "subject"),
                context.getString(R.string.unknown_genre)
        );

        String description = firstNonEmpty(
                getFirstTagText(document, "dc:description"),
                getFirstTagText(document, "description"),
                context.getString(R.string.no_description)
        );

        String language = firstNonEmpty(
                getFirstTagText(document, "dc:language"),
                getFirstTagText(document, "language"),
                "en"
        );

        float rating = parseRating(document);

        String coverHref = findCoverHref(document);
        byte[] coverBytes = null;
        if (!TextUtils.isEmpty(coverHref)) {
            String resolvedCoverPath = resolveRelativePath(opfPath, coverHref);
            coverBytes = getZipEntryBytes(epubBytes, resolvedCoverPath);
        }

        BookEntity bookEntity = new BookEntity();
        bookEntity.setAssetPath(assetPath);
        bookEntity.setTitle(title);
        bookEntity.setAuthor(author);
        bookEntity.setGenre(genre);
        bookEntity.setDescription(description);
        bookEntity.setRating(rating);
        bookEntity.setCoverImage(coverBytes);
        bookEntity.setLanguage(language);
        return bookEntity;
    }

    private static float parseRating(Document document) {
        Element packageElement = document.getDocumentElement();
        if (packageElement == null) {
            return 4.2f;
        }

        for (int index = 0; index < packageElement.getElementsByTagName("meta").getLength(); index++) {
            Element metaElement = (Element) packageElement.getElementsByTagName("meta").item(index);
            if (metaElement == null) {
                continue;
            }

            String name = metaElement.getAttribute("name");
            String property = metaElement.getAttribute("property");
            String content = metaElement.getAttribute("content");
            String textContent = metaElement.getTextContent();

            if ("rating".equalsIgnoreCase(name)
                    || "calibre:rating".equalsIgnoreCase(name)
                    || "rating".equalsIgnoreCase(property)) {
                String ratingValue = !TextUtils.isEmpty(content) ? content : textContent;
                try {
                    return Float.parseFloat(ratingValue.trim());
                } catch (Exception ignored) {
                    return 4.2f;
                }
            }
        }
        return 4.2f;
    }

    private static String getOpfPath(byte[] epubBytes) throws Exception {
        byte[] containerBytes = getZipEntryBytes(epubBytes, "META-INF/container.xml");
        if (containerBytes == null) {
            return null;
        }

        Document containerDocument = parseXml(containerBytes);
        Element rootElement = containerDocument.getDocumentElement();
        if (rootElement == null) {
            return null;
        }

        for (int index = 0; index < rootElement.getElementsByTagName("rootfile").getLength(); index++) {
            Element rootfile = (Element) rootElement.getElementsByTagName("rootfile").item(index);
            if (rootfile != null) {
                String fullPath = rootfile.getAttribute("full-path");
                if (!TextUtils.isEmpty(fullPath)) {
                    return fullPath;
                }
            }
        }
        return null;
    }

    private static String getFirstTagText(Document document, String tagName) {
        if (document == null || TextUtils.isEmpty(tagName)) {
            return null;
        }

        for (int index = 0; index < document.getElementsByTagName(tagName).getLength(); index++) {
            Node node = document.getElementsByTagName(tagName).item(index);
            if (node != null && !TextUtils.isEmpty(node.getTextContent())) {
                return node.getTextContent().trim();
            }
        }

        // Fallback for namespace-aware DOM implementations that may drop the prefix.
        String normalized = tagName.contains(":") ? tagName.substring(tagName.indexOf(':') + 1) : tagName;
        for (int index = 0; index < document.getElementsByTagName(normalized).getLength(); index++) {
            Node node = document.getElementsByTagName(normalized).item(index);
            if (node != null && !TextUtils.isEmpty(node.getTextContent())) {
                return node.getTextContent().trim();
            }
        }

        return null;
    }

    private static String findCoverHref(Document document) {
        Element root = document.getDocumentElement();
        if (root == null) {
            return null;
        }

        String coverId = null;

        for (int index = 0; index < root.getElementsByTagName("meta").getLength(); index++) {
            Element metaElement = (Element) root.getElementsByTagName("meta").item(index);
            if (metaElement == null) {
                continue;
            }

            String name = metaElement.getAttribute("name");
            if ("cover".equalsIgnoreCase(name)) {
                coverId = metaElement.getAttribute("content");
                break;
            }
        }

        for (int index = 0; index < root.getElementsByTagName("item").getLength(); index++) {
            Element itemElement = (Element) root.getElementsByTagName("item").item(index);
            if (itemElement == null) {
                continue;
            }

            String properties = itemElement.getAttribute("properties");
            String itemId = itemElement.getAttribute("id");
            String href = itemElement.getAttribute("href");

            if (!TextUtils.isEmpty(properties) && properties.toLowerCase(Locale.US).contains("cover-image")) {
                return href;
            }

            if (!TextUtils.isEmpty(coverId) && coverId.equals(itemId)) {
                return href;
            }
        }

        return null;
    }

    private static Document parseXml(byte[] xmlBytes) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(false);
        return factory.newDocumentBuilder().parse(new ByteArrayInputStream(xmlBytes));
    }

    private static byte[] getZipEntryBytes(byte[] archiveBytes, String entryName) throws Exception {
        try (ZipInputStream zipInputStream = new ZipInputStream(new ByteArrayInputStream(archiveBytes))) {
            ZipEntry zipEntry;
            while ((zipEntry = zipInputStream.getNextEntry()) != null) {
                if (entryName.equals(zipEntry.getName())) {
                    return FileUtils.readAllBytes(zipInputStream);
                }
            }
        }
        return null;
    }

    private static String resolveRelativePath(String basePath, String relativePath) {
        if (TextUtils.isEmpty(relativePath)) {
            return null;
        }

        if (!relativePath.contains("../") && !relativePath.startsWith("./")) {
            int separatorIndex = basePath.lastIndexOf('/');
            if (separatorIndex == -1) {
                return relativePath;
            }
            return basePath.substring(0, separatorIndex + 1) + relativePath;
        }

        ArrayDeque<String> segments = new ArrayDeque<>();
        int separatorIndex = basePath.lastIndexOf('/');
        String baseDirectory = separatorIndex == -1 ? "" : basePath.substring(0, separatorIndex);
        String combined = baseDirectory + "/" + relativePath;

        for (String part : combined.split("/")) {
            if (part.isEmpty() || ".".equals(part)) {
                continue;
            }
            if ("..".equals(part)) {
                if (!segments.isEmpty()) {
                    segments.removeLast();
                }
            } else {
                segments.addLast(part);
            }
        }

        StringBuilder builder = new StringBuilder();
        while (!segments.isEmpty()) {
            builder.append(segments.removeFirst());
            if (!segments.isEmpty()) {
                builder.append('/');
            }
        }
        return builder.toString();
    }

    private static String getFallbackTitleFromAssetPath(String assetPath) {
        String fileName = assetPath;
        int separator = fileName.lastIndexOf('/');
        if (separator != -1) {
            fileName = fileName.substring(separator + 1);
        }
        int extension = fileName.lastIndexOf('.');
        if (extension != -1) {
            fileName = fileName.substring(0, extension);
        }
        fileName = fileName.replace("_", " ").replace("-", " ").trim();

        String[] parts = fileName.split("\\s+");
        StringBuilder builder = new StringBuilder();
        for (String part : parts) {
            if (part.isEmpty()) {
                continue;
            }
            builder.append(part.substring(0, 1).toUpperCase(Locale.getDefault()));
            if (part.length() > 1) {
                builder.append(part.substring(1).toLowerCase(Locale.getDefault()));
            }
            builder.append(' ');
        }
        return builder.toString().trim();
    }

    private static String firstNonEmpty(String... values) {
        if (values == null) {
            return "";
        }

        for (String value : values) {
            if (!TextUtils.isEmpty(value)) {
                return value.trim();
            }
        }
        return "";
    }
}
