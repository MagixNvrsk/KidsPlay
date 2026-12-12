package ru.magixnvrsk.kidsplay.parental;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;

/** First-run wizard. Uses SAF where available and explicit legacy paths on API 13-18. */
public class SetupActivity extends Activity {
    private static final int REQUEST_VIDEO = 101;
    private static final int REQUEST_AUDIO = 102;
    private static final int REQUEST_PHOTO = 103;
    private String theme = "boys";
    private EditText pin;
    private EditText confirm;
    private EditText[] legacyPaths = new EditText[3];
    private final String[] labels = {"Видео", "Музыка", "Фото"};
    private final String[] keys = {"folder_video", "folder_audio", "folder_photo"};
    private int pendingRequest;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        showWizard();
    }

    private void showWizard() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(16), dp(20), dp(16));
        root.setGravity(Gravity.CENTER_VERTICAL);
        root.setBackgroundColor(0xFF102B3A);

        TextView title = text("Настройка KidsPlay", 28);
        root.addView(title);
        root.addView(text("1. Выберите оформление", 20));

        RadioGroup themes = new RadioGroup(this);
        themes.setOrientation(RadioGroup.VERTICAL);
        RadioButton boys = new RadioButton(this);
        boys.setText("Мальчики — космос и динозавры");
        boys.setTextSize(18);
        boys.setTextColor(0xFFFFFFFF);
        boys.setChecked(true);
        RadioButton girls = new RadioButton(this);
        girls.setText("Девочки — принцессы и единороги");
        girls.setTextSize(18);
        girls.setTextColor(0xFFFFFFFF);
        themes.addView(boys);
        themes.addView(girls);
        themes.setOnCheckedChangeListener((group, checkedId) -> theme =
                checkedId == girls.getId() ? "girls" : "boys");
        // IDs are assigned explicitly for reliable API-13 compatibility.
        boys.setId(2001);
        girls.setId(2002);
        root.addView(themes);

        root.addView(text("2. Придумайте PIN из четырёх цифр", 20));
        pin = new EditText(this);
        pin.setHint("Новый PIN");
        pin.setInputType(2);
        pin.setTextSize(22);
        root.addView(pin, matchHeight(56));
        confirm = new EditText(this);
        confirm.setHint("Повторите PIN");
        confirm.setInputType(2);
        confirm.setTextSize(22);
        root.addView(confirm, matchHeight(56));

        root.addView(text("3. Папки с контентом", 20));
        if (Build.VERSION.SDK_INT >= 21) {
            addFolderButton(root, "Выбрать папку видео", REQUEST_VIDEO);
            addFolderButton(root, "Выбрать папку музыки", REQUEST_AUDIO);
            addFolderButton(root, "Выбрать папку фото", REQUEST_PHOTO);
            root.addView(text("В каждой выбранной папке будут учитываться подпапки.", 14));
        } else {
            String base = Environment.getExternalStorageDirectory().getAbsolutePath();
            for (int i = 0; i < 3; i++) {
                root.addView(text(labels[i] + " — путь к папке", 16));
                legacyPaths[i] = new EditText(this);
                legacyPaths[i].setSingleLine(true);
                legacyPaths[i].setText(base + File.separator + labels[i]);
                legacyPaths[i].setTextSize(16);
                root.addView(legacyPaths[i], matchHeight(52));
            }
            root.addView(text("На Android 3.2 укажите существующие папки на карте памяти.", 14));
        }

        Button finish = new Button(this);
        finish.setText("Сохранить и начать");
        finish.setTextSize(20);
        finish.setOnClickListener(v -> save());
        root.addView(finish, matchHeight(64));

        setContentView(root);
    }

    private void addFolderButton(LinearLayout root, String label, int request) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextSize(17);
        button.setOnClickListener(v -> chooseTree(request));
        root.addView(button, matchHeight(56));
    }

    private void chooseTree(int request) {
        if (Build.VERSION.SDK_INT < 21) return;
        pendingRequest = request;
        Intent intent = new Intent("android.intent.action.OPEN_DOCUMENT_TREE");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        try {
            startActivityForResult(intent, request);
        } catch (Exception e) {
            Toast.makeText(this, "Выбор папок недоступен на этом устройстве", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (result != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        try {
            getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } catch (Exception ignored) { }
        String key = request == REQUEST_VIDEO ? keys[0]
                : request == REQUEST_AUDIO ? keys[1] : keys[2];
        getSharedPreferences("kidsplay_settings", MODE_PRIVATE).edit()
                .putString(key + "_uri", uri.toString()).apply();
        Toast.makeText(this, "Папка сохранена", Toast.LENGTH_SHORT).show();
    }

    private void save() {
        String first = pin.getText().toString();
        String second = confirm.getText().toString();
        if (!first.matches("[0-9]{4}")) {
            pin.setError("Нужно ровно четыре цифры");
            return;
        }
        if (!first.equals(second)) {
            confirm.setError("PIN не совпадает");
            return;
        }
        SharedPreferences.Editor editor = getSharedPreferences("kidsplay_settings", MODE_PRIVATE)
                .edit().putString("theme", theme).putBoolean("setup_complete", true);
        if (Build.VERSION.SDK_INT < 21) {
            for (int i = 0; i < legacyPaths.length; i++) {
                String path = legacyPaths[i].getText().toString().trim();
                if (path.length() > 0) editor.putString(keys[i], path);
            }
        }
        if (!editor.commit() || !PinStore.setPin(this, first)) {
            new AlertDialog.Builder(this).setMessage("Не удалось сохранить настройки. Попробуйте ещё раз.")
                    .setPositiveButton("OK", null).show();
            return;
        }
        startActivity(new Intent(this, ru.magixnvrsk.kidsplay.MainActivity.class));
        finish();
    }

    private TextView text(String value, int size) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextColor(0xFFFFFFFF);
        view.setTextSize(size);
        view.setPadding(0, dp(5), 0, dp(5));
        return view;
    }

    private LinearLayout.LayoutParams matchHeight(int height) {
        return new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(height));
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
