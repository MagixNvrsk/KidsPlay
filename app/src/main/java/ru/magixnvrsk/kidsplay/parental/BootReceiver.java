package ru.magixnvrsk.kidsplay.parental;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * Boot hook. Launching an Activity from background is restricted on modern Android;
 * the receiver intentionally does not force-launch the UI until parental opt-in
 * and per-version behavior are implemented.
 */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        // Autostart preference and OS-version policy are implemented in the parental stage.
    }
}
