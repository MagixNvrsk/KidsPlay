package ru.magixnvrsk.kidsplay;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import ru.magixnvrsk.kidsplay.parental.ParentSettingsActivity;\nimport ru.magixnvrsk.kidsplay.parental.SetupActivity;\nimport ru.magixnvrsk.kidsplay.library.LibraryActivity;\nimport ru.magixnvrsk.kidsplay.library.LegacyMediaScanner;
import ru.magixnvrsk.kidsplay.theme.ThemePalette;

/**
 * Initial KidsPlay launcher screen. Kept platform-native for API 13 compatibility.
 */
public class MainActivity extends Activity {
    private ThemePalette palette;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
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
        root.addView(title, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(76)));

        addTile(root, "▶   Видео");
        addTile(root, "♫   Музыка");
        addTile(root, "▣   Фото");

        Button parent = new Button(this);
        parent.setText("Родителям");
        parent.setTextSize(18);
        parent.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                startActivity(new Intent(MainActivity.this, ParentSettingsActivity.class));
            }
        });
        root.addView(parent, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(64)));

        setContentView(root);
    }

    private void addTile(LinearLayout root, String label, String type) {
        Button tile = new Button(this);
        tile.setText(label);
        tile.setTextSize(24);
        tile.setTextColor(palette.tileText);
        tile.setBackgroundColor(palette.tile);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(88));
        lp.setMargins(0, dp(8), 0, dp(8));
        root.addView(tile, lp);
        // Navigation to each library is added with the library-scan stage.
        tile.setEnabled(false);
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
