package ru.magixnvrsk.kidsplay.library;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/** Small SQLite cache compatible with Android API 13. */
public class MediaLibraryDb extends SQLiteOpenHelper {
    private static final String DB_NAME = "kidsplay_library.db";
    private static final int DB_VERSION = 1;

    public MediaLibraryDb(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE media (_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "path TEXT NOT NULL UNIQUE, name TEXT NOT NULL, type TEXT NOT NULL, "
                + "parent TEXT, modified INTEGER NOT NULL)");
        db.execSQL("CREATE INDEX media_type_name ON media(type, name COLLATE NOCASE)");
    }

    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Future schema migrations are added here; do not discard the user's cache.
    }

    public void beginReplace(String type) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        db.delete("media", "type=?", new String[]{type});
    }

    public void add(String path, String name, String type, String parent, long modified) {
        ContentValues values = new ContentValues();
        values.put("path", path);
        values.put("name", name);
        values.put("type", type);
        values.put("parent", parent);
        values.put("modified", modified);
        getWritableDatabase().insertWithOnConflict("media", null, values, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public void finishReplace() {
        SQLiteDatabase db = getWritableDatabase();
        db.setTransactionSuccessful();
        db.endTransaction();
    }

    public void cancelReplace() {
        getWritableDatabase().endTransaction();
    }

    public Cursor list(String type) {
        return getReadableDatabase().query("media",
                new String[]{"_id", "path", "name", "type", "parent", "modified"},
                "type=?", new String[]{type}, null, null, "name COLLATE NOCASE ASC");
    }

    public int count(String type) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM media WHERE type=?", new String[]{type});
        try { return c.moveToFirst() ? c.getInt(0) : 0; }
        finally { c.close(); }
    }
}
