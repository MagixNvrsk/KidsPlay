package ru.magixnvrsk.kidsplay.library;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.provider.DocumentsContract;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/** SAF tree scanner for API 21+. Keep this class isolated from API-13 code paths. */
public class SafMediaScanner {
    private final ContentResolver resolver;
    private final MediaLibraryDb database;
    private int found;
    private final Set<String> visited = new HashSet<String>();

    public SafMediaScanner(Context context, MediaLibraryDb database) {
        if (Build.VERSION.SDK_INT < 21) throw new IllegalStateException("SAF requires API 21");
        this.resolver = context.getContentResolver();
        this.database = database;
    }

    public int scan(Uri treeUri, String type) {
        if (treeUri == null) return 0;
        found = 0;
        visited.clear();
        database.beginReplace(type);
        try {
            String rootId = DocumentsContract.getTreeDocumentId(treeUri);
            walk(treeUri, rootId, type);
            database.finishReplace();
            return found;
        } catch (RuntimeException error) {
            database.cancelReplace();
            throw error;
        }
    }

    private void walk(Uri treeUri, String documentId, String type) {
        if (!visited.add(documentId)) return;
        Uri childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, documentId);
        Cursor cursor = null;
        try {
            cursor = resolver.query(childrenUri,
                    new String[]{DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                            DocumentsContract.Document.COLUMN_MIME_TYPE,
                            DocumentsContract.Document.COLUMN_LAST_MODIFIED},
                    null, null, null);
            if (cursor == null) return;
            int idCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID);
            int nameCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME);
            int mimeCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_MIME_TYPE);
            int modifiedCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_LAST_MODIFIED);
            while (cursor.moveToNext()) {
                String id = cursor.getString(idCol);
                String name = cursor.getString(nameCol);
                String mime = cursor.getString(mimeCol);
                long modified = modifiedCol >= 0 ? cursor.getLong(modifiedCol) : 0L;
                if (DocumentsContract.Document.MIME_TYPE_DIR.equals(mime)) {
                    walk(treeUri, id, type);
                } else if (name != null && accepts(name, type)) {
                    Uri documentUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, id);
                    database.add(documentUri.toString(), name, type, documentId, modified);
                    found++;
                }
            }
        } finally {
            if (cursor != null) cursor.close();
        }
    }

    private boolean accepts(String name, String type) {
        int dot = name.lastIndexOf('.');
        if (dot < 0 || dot == name.length() - 1) return false;
        String ext = name.substring(dot + 1).toLowerCase(Locale.US);
        if (LegacyMediaScanner.VIDEO.equals(type))
            return has(ext, "mp4", "3gp", "mkv", "webm", "avi");
        if (LegacyMediaScanner.AUDIO.equals(type)) {
            if ("flac".equals(ext) && Build.VERSION.SDK_INT < 21) return false;
            return has(ext, "mp3", "aac", "ogg", "wav", "m4a", "flac");
        }
        if (LegacyMediaScanner.PHOTO.equals(type))
            return has(ext, "jpg", "jpeg", "png", "webp", "bmp", "gif");
        return false;
    }

    private boolean has(String value, String... options) {
        for (String option : options) if (option.equals(value)) return true;
        return false;
    }
}
