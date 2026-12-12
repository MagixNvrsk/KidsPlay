package ru.magixnvrsk.kidsplay.parental;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.TextView;

/**
 * Placeholder entry point. The PIN gate and setup wizard are implemented in stage 1.
 */
public class ParentSettingsActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TextView message = new TextView(this);
        message.setText("Родительский режим будет доступен после настройки PIN.");
        message.setTextSize(20);
        message.setGravity(Gravity.CENTER);
        message.setPadding(24, 24, 24, 24);
        setContentView(message);
    }
}
