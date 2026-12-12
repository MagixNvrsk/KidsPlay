package ru.magixnvrsk.kidsplay.library;

import java.io.File;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Recursive scanner for explicitly selected filesystem roots (legacy storage devices).
 * Call only after a parent-initiated library refresh.
 */
public class LegacyMediaScanner {
    public static final String VIDEO = "video";
    public static final String AUDIO = "audio";
    public static final String PHOTO = "photo";

    private static final Set<String> VIDEO_EXT = set("mp4", "3gp", "mkv", "webm", "avi");
    private static final Set<String> AUDIO_EXT = set("mp3", "aac", "ogg", "wav", "m4a", "flac");
    private static final Set<String> PHOTO_EXT = set("jpg", "jpeg", "png", "webp", "bmp", "gif");

    private final MediaLibraryDb database;
    private int found;

    public LegacyMediaScanner(MediaLibraryDb database) {
        this.database = database;
    }

    public int scan(String rootPath, String type) {
        if (rootPath == null || rootPath.trim().length() == 0) return 0;
        Set<String> visited = new HashSet<String>();
        found = 0;
        database.beginReplace(type);
        try {
            walk(new File(rootPath), type, visited);
            database.finishReplace();
            return found;
        } catch (RuntimeException error) {
            database.cancelReplace();
            throw error;
        }
    }

    private void walk(File folder, String type, Set<String> visited) {
        if (folder == null || !folder.isDirectory() || !folder.canRead()) return;
        try {
            String canonical = folder.getCanonicalPath();
            if (!visited.add(canonical)) return;
        } catch (Exception ignored) {
            return;
        }

        File[] children = folder.listFiles();
        if (children == null) return;
        java.util.Arrays.sort(children, (a, b) -> a.getName().compareToIgnoreCase(b.getName()));
        for (File child : children) {
            if (child.isDirectory()) {
                walk(child, type, visited);
            } else if (child.isFile() && child.canRead() && accepts(child.getName(), type)) {
                database.add(child.getAbsolutePath(), child.getName(), type,
                        folder.getAbsolutePath(), child.lastModified());
                found++;
            }
        }
    }

    private boolean accepts(String name, String type) {
        int dot = name.lastIndexOf('.');
        if (dot < 0 || dot == name.length() - 1) return false;
        String ext = name.substring(dot + 1).toLowerCase(Locale.US);
        if (VIDEO.equals(type)) return VIDEO_EXT.contains(ext);
        if (AUDIO.equals(type)) return AUDIO_EXT.contains(ext)
                && (!"flac".equals(ext) || android.os.Build.VERSION.SDK_INT >= 21);
        if (PHOTO.equals(type)) return PHOTO_EXT.contains(ext);
        return false;
    }

    private static Set<String> set(String... values) {
        Set<String> result = new HashSet<String>();
        for (String value : values) result.add(value);
        return result;
    }
}
