package ru.magixnvrsk.kidsplay.parental;

import android.app.Activity;\nimport android.app.ProgressDialog;\nimport android.os.AsyncTask;
import android.app.AlertDialog;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;\nimport ru.magixnvrsk.kidsplay.library.LibraryManager;\nimport ru.magixnvrsk.kidsplay.library.LegacyMediaScanner;

/** PIN gate for every entry into the parent area. */
public class ParentSettingsActivity extends Activity {
    private static final String PREFS = "kidsplay_settings";
    private static final String FAILS = "pin_failures";
    private static final String LOCK_UNTIL = "pin_lock_until";

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (!PinStore.isConfigured(this)) { finish(); return; }
        showPinGate();
    }

    private void showPinGate() {
        long until = getSharedPreferences(PREFS, MODE_PRIVATE).getLong(LOCK_UNTIL, 0L);
        if (System.currentTimeMillis() < until) {
            long seconds = (until - System.currentTimeMillis() + 999L) / 1000L;
            new AlertDialog.Builder(this).setTitle("Подождите")
                    .setMessage("Повторить ввод PIN можно через " + seconds + " сек.")
                    .setPositiveButton("OK", (d, w) -> finish()).show();
            return;
        }
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(dp(24), dp(24), dp(24), dp(24));
        TextView title = new TextView(this);
        title.setText("Родительский режим");
        title.setTextSize(26);
        title.setGravity(Gravity.CENTER);
        root.addView(title);
        EditText entry = new EditText(this);
        entry.setHint("Введите PIN");
        entry.setInputType(2);
        entry.setTextSize(24);
        root.addView(entry, new LinearLayout.LayoutParams(-1, dp(64)));
        Button enter = new Button(this);
        enter.setText("Продолжить");
        enter.setTextSize(20);
        root.addView(enter, new LinearLayout.LayoutParams(-1, dp(64)));
        enter.setOnClickListener(v -> {
            if (PinStore.verify(this, entry.getText().toString())) {
                getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                        .putInt(FAILS, 0).remove(LOCK_UNTIL).apply();
                showParentHome();
            } else {
                int failures = getSharedPreferences(PREFS, MODE_PRIVATE).getInt(FAILS, 0) + 1;
                android.content.SharedPreferences.Editor edit = getSharedPreferences(PREFS, MODE_PRIVATE)
                        .edit().putInt(FAILS, failures);
                if (failures >= 5) {
                    edit.putLong(LOCK_UNTIL, System.currentTimeMillis() + 30000L).putInt(FAILS, 0).apply();
                    Toast.makeText(this, "Слишком много попыток. Подождите 30 секунд.", Toast.LENGTH_LONG).show();
                    finish();
                } else {
                    edit.apply();
                    entry.setError("Неверный PIN");
                }
            }
        });
        setContentView(root);
    }

    private void showParentHome() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(20), dp(20), dp(20));
        TextView title = new TextView(this);
        title.setText("Настройки для родителей");
        title.setTextSize(26);
        root.addView(title);
        Button boys = new Button(this);
        boys.setText("Тема: Мальчики");
        boys.setOnClickListener(v -> setTheme("boys"));
        root.addView(boys);
        Button girls = new Button(this);
        girls.setText("Тема: Девочки");
        girls.setOnClickListener(v -> setTheme("girls"));
        root.addView(girls);
        Button refresh = new Button(this);\n        refresh.setText("Обновить библиотеку");\n        refresh.setOnClickListener(v -> refreshLibrary());\n        root.addView(refresh);\n\n        Button changePin = new Button(this);
        changePin.setText("Сменить PIN");
        changePin.setOnClickListener(v -> changePin());
        root.addView(changePin);
        Button close = new Button(this);
        close.setText("Готово");
        close.setOnClickListener(v -> finish());
        root.addView(close);
        setContentView(root);
    }

    private void refreshLibrary() {\n        ProgressDialog dialog = new ProgressDialog(this);\n        dialog.setMessage("Сканирование папок…");\n        dialog.setCancelable(false);\n        new AsyncTask<Void, Void, int[]>() {\n            @Override protected void onPreExecute() { dialog.show(); }\n            @Override protected int[] doInBackground(Void... unused) {\n                int[] counts = new int[3];\n                String[] types = {LegacyMediaScanner.VIDEO, LegacyMediaScanner.AUDIO, LegacyMediaScanner.PHOTO};\n                for (int i = 0; i < types.length; i++) {\n                    try { counts[i] = LibraryManager.refresh(ParentSettingsActivity.this, types[i]); }\n                    catch (Exception ignored) { counts[i] = -1; }\n                }\n                return counts;\n            }\n            @Override protected void onPostExecute(int[] counts) {\n                if (dialog.isShowing()) dialog.dismiss();\n                Toast.makeText(ParentSettingsActivity.this,\n                        "Найдено: видео " + counts[0] + ", музыка " + counts[1] + ", фото " + counts[2],\n                        Toast.LENGTH_LONG).show();\n            }\n        }.execute();\n    }\n\n    private void setTheme(String value) {
        getSharedPreferences(PREFS, MODE_PRIVATE).edit().putString("theme", value).apply();
        Toast.makeText(this, "Тема изменена. Она применится на главном экране.", Toast.LENGTH_SHORT).show();
    }

    private void changePin() {
        EditText field = new EditText(this);
        field.setHint("Новый PIN из 4 цифр");
        field.setInputType(2);
        new AlertDialog.Builder(this).setTitle("Смена PIN").setView(field)
                .setPositiveButton("Сохранить", (dialog, which) -> {
                    if (PinStore.setPin(this, field.getText().toString()))
                        Toast.makeText(this, "PIN изменён", Toast.LENGTH_SHORT).show();
                    else Toast.makeText(this, "Введите ровно четыре цифры", Toast.LENGTH_LONG).show();
                }).setNegativeButton("Отмена", null).show();
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
