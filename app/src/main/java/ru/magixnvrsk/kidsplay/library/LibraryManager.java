package ru.magixnvrsk.kidsplay.library;

import android.content.Context;
import android.net.Uri;
import android.os.Build;

/** Explicit, synchronous library refresh requested from the parent area. */
public final class LibraryManager {
    private LibraryManager() { }

    public static int refresh(Context context, String type) {
        android.content.SharedPreferences prefs =
                context.getSharedPreferences("kidsplay_settings", Context.MODE_PRIVATE);
        MediaLibraryDb db = new MediaLibraryDb(context);
        try {
            if (Build.VERSION.SDK_INT >= 21) {
                String value = prefs.getString(key(type) + "_uri", null);
                if (value == null) return 0;
                return new SafMediaScanner(context, db).scan(Uri.parse(value), type);
            }
            String path = prefs.getString(key(type), null);
            if (path == null) return 0;
            return new LegacyMediaScanner(db).scan(path, type);
        } finally {
            db.close();
        }
    }

    private static String key(String type) {
        if (LegacyMediaScanner.VIDEO.equals(type)) return "folder_video";
        if (LegacyMediaScanner.AUDIO.equals(type)) return "folder_audio";
        return "folder_photo";
    }
}
