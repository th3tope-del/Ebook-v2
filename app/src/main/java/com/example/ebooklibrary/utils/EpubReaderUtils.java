package com.example.ebooklibrary.utils;

import android.content.Context;
import android.text.TextUtils;
import android.webkit.MimeTypeMap;

import androidx.annotation.NonNull;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import javax.xml.parsers.DocumentBuilderFactory;

/**
 * Simple EPUB extraction and spine parsing utility used by the in-app WebView reader.
 * This avoids relying on external reader SDKs that may have unavailable transitive dependencies.
 */
public final class EpubReaderUtils {

    private EpubReaderUtils() {
    }

    @NonNull
    public static ParsedEpub prepareBook(@NonNull Context context, @NonNull String assetPath) throws Exception {
        File targetRoot = new File(context.getCacheDir(), "epub_reader");
        if (!targetRoot.exists()) {
            //noinspection ResultOfMethodCallIgnored
            targetRoot.mkdirs();
        }

        String safeFolderName = assetPath.replace('/', '_').replace('.', '_');
        File extractDir = new File(targetRoot, safeFolderName);
        File readyMarker = new File(extractDir, ".ready");

        if (!readyMarker.exists()) {
            deleteRecursively(extractDir);
            //noinspection ResultOfMethodCallIgnored
            extractDir.mkdirs();
            unzipAsset(context, assetPath, extractDir);
            //noinspection ResultOfMethodCallIgnored
            readyMarker.createNewFile();
        }

        File containerFile = new File(extractDir, "META-INF/container.xml");
        if (!containerFile.exists()) {
            throw new IllegalStateException("container.xml not found in EPUB");
        }

        Document containerDocument = parseXml(new FileInputStream(containerFile));
        String opfRelativePath = getContainerOpfPath(containerDocument);
        if (TextUtils.isEmpty(opfRelativePath)) {
            throw new IllegalStateException("Package OPF path not found in container.xml");
        }

        File opfFile = new File(extractDir, opfRelativePath);
        if (!opfFile.exists()) {
            throw new IllegalStateException("OPF file not found: " + opfRelativePath);
        }

        Document opfDocument = parseXml(new FileInputStream(opfFile));
        File opfParentDir = opfFile.getParentFile();

        String title = firstNonEmpty(
                getFirstTagText(opfDocument, "dc:title"),
                getFirstTagText(opfDocument, "title"),
                fallbackTitle(assetPath)
        );

        LinkedHashMap<String, ManifestItem> manifest = readManifest(opfDocument, opfParentDir);
        List<File> spineFiles = readSpine(opfDocument, manifest);
        if (spineFiles.isEmpty()) {
            throw new IllegalStateException("No readable chapters found in EPUB spine");
        }

        return new ParsedEpub(title, extractDir, spineFiles);
    }

    private static void unzipAsset(Context context, String assetPath, File outputDir) throws Exception {
        try (InputStream inputStream = context.getAssets().open(assetPath);
             ZipInputStream zipInputStream = new ZipInputStream(inputStream)) {
            ZipEntry entry;
            byte[] buffer = new byte[8192];
            while ((entry = zipInputStream.getNextEntry()) != null) {
                File outFile = new File(outputDir, entry.getName());
                String canonicalOutputDir = outputDir.getCanonicalPath() + File.separator;
                String canonicalOutFile = outFile.getCanonicalPath();
                if (!canonicalOutFile.startsWith(canonicalOutputDir)) {
                    throw new SecurityException("Blocked zip traversal entry: " + entry.getName());
                }

                if (entry.isDirectory()) {
                    //noinspection ResultOfMethodCallIgnored
                    outFile.mkdirs();
                } else {
                    File parent = outFile.getParentFile();
                    if (parent != null && !parent.exists()) {
                        //noinspection ResultOfMethodCallIgnored
                        parent.mkdirs();
                    }
                    try (FileOutputStream outputStream = new FileOutputStream(outFile)) {
                        int count;
                        while ((count = zipInputStream.read(buffer)) != -1) {
                            outputStream.write(buffer, 0, count);
                        }
                    }
                }
                zipInputStream.closeEntry();
            }
        }
    }

    private static Document parseXml(InputStream inputStream) throws Exception {
        try (InputStream stream = inputStream) {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(false);
            return factory.newDocumentBuilder().parse(stream);
        }
    }

    private static String getContainerOpfPath(Document document) {
        Element rootElement = document.getDocumentElement();
        if (rootElement == null) {
            return null;
        }
        for (int index = 0; index < rootElement.getElementsByTagName("rootfile").getLength(); index++) {
            Element element = (Element) rootElement.getElementsByTagName("rootfile").item(index);
            if (element != null) {
                String fullPath = element.getAttribute("full-path");
                if (!TextUtils.isEmpty(fullPath)) {
                    return fullPath;
                }
            }
        }
        return null;
    }

    private static LinkedHashMap<String, ManifestItem> readManifest(Document document, File opfParentDir) {
        LinkedHashMap<String, ManifestItem> map = new LinkedHashMap<>();
        Element root = document.getDocumentElement();
        if (root == null) {
            return map;
        }

        for (int index = 0; index < root.getElementsByTagName("item").getLength(); index++) {
            Element itemElement = (Element) root.getElementsByTagName("item").item(index);
            if (itemElement == null) {
                continue;
            }
            String id = itemElement.getAttribute("id");
            String href = itemElement.getAttribute("href");
            String mediaType = itemElement.getAttribute("media-type");
            if (TextUtils.isEmpty(id) || TextUtils.isEmpty(href)) {
                continue;
            }
            File file = new File(opfParentDir, href);
            map.put(id, new ManifestItem(id, href, mediaType, file));
        }
        return map;
    }

    private static List<File> readSpine(Document document, Map<String, ManifestItem> manifest) {
        List<File> chapterFiles = new ArrayList<>();
        Element root = document.getDocumentElement();
        if (root == null) {
            return chapterFiles;
        }

        for (int index = 0; index < root.getElementsByTagName("itemref").getLength(); index++) {
            Element itemRef = (Element) root.getElementsByTagName("itemref").item(index);
            if (itemRef == null) {
                continue;
            }
            String idref = itemRef.getAttribute("idref");
            ManifestItem item = manifest.get(idref);
            if (item == null || item.file == null || !item.file.exists()) {
                continue;
            }

            String mediaType = item.mediaType == null ? "" : item.mediaType.toLowerCase(Locale.US);
            boolean readable = mediaType.contains("html") || mediaType.contains("xhtml") || mediaType.contains("xml");
            if (!readable) {
                String extension = MimeTypeMap.getFileExtensionFromUrl(item.file.getAbsolutePath());
                readable = "xhtml".equalsIgnoreCase(extension)
                        || "html".equalsIgnoreCase(extension)
                        || "htm".equalsIgnoreCase(extension);
            }

            if (readable) {
                chapterFiles.add(item.file);
            }
        }
        return chapterFiles;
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

        String normalized = tagName.contains(":") ? tagName.substring(tagName.indexOf(':') + 1) : tagName;
        for (int index = 0; index < document.getElementsByTagName(normalized).getLength(); index++) {
            Node node = document.getElementsByTagName(normalized).item(index);
            if (node != null && !TextUtils.isEmpty(node.getTextContent())) {
                return node.getTextContent().trim();
            }
        }
        return null;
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

    private static String fallbackTitle(String assetPath) {
        String name = assetPath;
        int slashIndex = name.lastIndexOf('/');
        if (slashIndex >= 0) {
            name = name.substring(slashIndex + 1);
        }
        int dotIndex = name.lastIndexOf('.');
        if (dotIndex >= 0) {
            name = name.substring(0, dotIndex);
        }
        return name.replace('_', ' ').replace('-', ' ').trim();
    }

    private static void deleteRecursively(File file) {
        if (file == null || !file.exists()) {
            return;
        }
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteRecursively(child);
                }
            }
        }
        //noinspection ResultOfMethodCallIgnored
        file.delete();
    }

    private static final class ManifestItem {
        final String id;
        final String href;
        final String mediaType;
        final File file;

        ManifestItem(String id, String href, String mediaType, File file) {
            this.id = id;
            this.href = href;
            this.mediaType = mediaType;
            this.file = file;
        }
    }

    public static final class ParsedEpub {
        private final String title;
        private final File rootDirectory;
        private final List<File> chapterFiles;

        ParsedEpub(String title, File rootDirectory, List<File> chapterFiles) {
            this.title = title;
            this.rootDirectory = rootDirectory;
            this.chapterFiles = chapterFiles;
        }

        public String getTitle() {
            return title;
        }

        public File getRootDirectory() {
            return rootDirectory;
        }

        public List<File> getChapterFiles() {
            return chapterFiles;
        }
    }
}
