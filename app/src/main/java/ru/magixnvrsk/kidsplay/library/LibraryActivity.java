package ru.magixnvrsk.kidsplay.library;

import android.app.Activity;
import android.database.Cursor;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;

/** Displays the locally cached files for one media category. */
public class LibraryActivity extends Activity {
    private String type;
    private MediaLibraryDb database;
    private ArrayAdapter<String> adapter;
    private final ArrayList<String> paths = new ArrayList<String>();

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        type = getIntent().getStringExtra("media_type");
        if (type == null) { finish(); return; }
        database = new MediaLibraryDb(this);
        showLibrary();
        loadItems();
    }

    private void showLibrary() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(12), dp(16), dp(12));
        TextView title = new TextView(this);
        title.setText(titleForType());
        title.setTextSize(26);
        title.setGravity(Gravity.CENTER);
        root.addView(title, new LinearLayout.LayoutParams(-1, dp(64)));
        ListView list = new ListView(this);
        adapter = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1,
                new ArrayList<String>());
        list.setAdapter(adapter);
        list.setOnItemClickListener((parent, view, position, id) ->
                Toast.makeText(this, "Проигрыватель будет подключён на следующем этапе", Toast.LENGTH_SHORT).show());
        root.addView(list, new LinearLayout.LayoutParams(-1, 0, 1));
        Button back = new Button(this);
        back.setText("Назад");
        back.setOnClickListener(v -> finish());
        root.addView(back, new LinearLayout.LayoutParams(-1, dp(60)));
        setContentView(root);
    }

    private void loadItems() {
        adapter.clear();
        Cursor cursor = database.list(type);
        try {
            while (cursor.moveToNext()) {
                adapter.add(cursor.getString(cursor.getColumnIndex("name")));
                paths.add(cursor.getString(cursor.getColumnIndex("path")));
            }
        } finally {
            cursor.close();
        }
        if (adapter.isEmpty()) {
            Toast.makeText(this, "Библиотека пока пуста. Родитель может обновить её в настройках.", Toast.LENGTH_LONG).show();
        }
    }

    private String titleForType() {
        if (LegacyMediaScanner.VIDEO.equals(type)) return "Мультфильмы";
        if (LegacyMediaScanner.AUDIO.equals(type)) return "Музыка";
        return "Фото";
    }

    @Override protected void onDestroy() {
        if (database != null) database.close();
        super.onDestroy();
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
