package ru.magixnvrsk.kidsplay;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import ru.magixnvrsk.kidsplay.library.LibraryActivity;
import ru.magixnvrsk.kidsplay.library.LegacyMediaScanner;
import ru.magixnvrsk.kidsplay.parental.ParentSettingsActivity;
import ru.magixnvrsk.kidsplay.parental.SetupActivity;
import ru.magixnvrsk.kidsplay.theme.ThemePalette;

/** KidsPlay launcher screen, implemented with platform widgets for API 13. */
public class MainActivity extends Activity {
    private ThemePalette palette;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (!getSharedPreferences("kidsplay_settings", MODE_PRIVATE)
                .getBoolean("setup_complete", false)) {
            startActivity(new Intent(this, SetupActivity.class));
            finish();
            return;
        }
        palette = ThemePalette.fromPreferences(this);
        showHome();
    }

    private void showHome() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(dp(20), dp(20), dp(20), dp(20));
        root.setBackgroundColor(palette.background);

        TextView title = new TextView(this);
        title.setText("KidsPlay");
        title.setTextColor(palette.foreground);
        title.setTextSize(30);
        title.setGravity(Gravity.CENTER);
        root.addView(title, new LinearLayout.LayoutParams(-1, dp(76)));

        addTile(root, "▶   Видео", LegacyMediaScanner.VIDEO);
        addTile(root, "♫   Музыка", LegacyMediaScanner.AUDIO);
        addTile(root, "▣   Фото", LegacyMediaScanner.PHOTO);

        Button parent = new Button(this);
        parent.setText("Родителям");
        parent.setTextSize(18);
        parent.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ParentSettingsActivity.class)));
        root.addView(parent, new LinearLayout.LayoutParams(-1, dp(64)));
        setContentView(root);
    }

    private void addTile(LinearLayout root, String label, String type) {
        Button tile = new Button(this);
        tile.setText(label);
        tile.setTextSize(24);
        tile.setTextColor(palette.tileText);
        tile.setBackgroundColor(palette.tile);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(88));
        lp.setMargins(0, dp(8), 0, dp(8));
        root.addView(tile, lp);
        tile.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, LibraryActivity.class);
            intent.putExtra("media_type", type);
            startActivity(intent);
        });
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
