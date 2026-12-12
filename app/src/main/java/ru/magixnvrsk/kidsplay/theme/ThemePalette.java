package ru.magixnvrsk.kidsplay.theme;

import android.content.Context;
import android.content.SharedPreferences;

import ru.magixnvrsk.kidsplay.R;

/** Small API-13-compatible palette shared by both visual themes. */
public final class ThemePalette {
    public final int background;
    public final int foreground;
    public final int tile;
    public final int tileText;

    private ThemePalette(int background, int foreground, int tile, int tileText) {
        this.background = background;
        this.foreground = foreground;
        this.tile = tile;
        this.tileText = tileText;
    }

    public static ThemePalette fromPreferences(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("kidsplay_settings", Context.MODE_PRIVATE);
        boolean girls = "girls".equals(prefs.getString("theme", "boys"));
        if (girls) {
            return new ThemePalette(0xFF24133D, 0xFFFFFFFF, 0xFFB34DD2, 0xFFFFFFFF);
        }
        return new ThemePalette(0xFF092B3A, 0xFFFFFFFF, 0xFF168C91, 0xFFFFFFFF);
    }
}
