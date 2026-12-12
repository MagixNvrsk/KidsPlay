package ru.magixnvrsk.kidsplay.parental;

import android.content.Context;
import android.content.SharedPreferences;

import java.security.MessageDigest;
import java.security.SecureRandom;

/** Local PIN storage. The clear-text PIN is never persisted. */
public final class PinStore {
    private static final String PREFS = "kidsplay_settings";
    private static final String SALT = "pin_salt";
    private static final String HASH = "pin_hash";

    private PinStore() { }

    public static boolean isConfigured(Context context) {
        SharedPreferences p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return p.contains(SALT) && p.contains(HASH);
    }

    public static boolean setPin(Context context, String pin) {
        if (pin == null || !pin.matches("[0-9]{4}")) return false;
        try {
            byte[] salt = new byte[16];
            new SecureRandom().nextBytes(salt);
            String saltHex = toHex(salt);
            String hash = hash(pin, salt);
            return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                    .edit().putString(SALT, saltHex).putString(HASH, hash).commit();
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean verify(Context context, String pin) {
        if (pin == null || !pin.matches("[0-9]{4}")) return false;
        SharedPreferences p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String saltHex = p.getString(SALT, null);
        String expected = p.getString(HASH, null);
        if (saltHex == null || expected == null) return false;
        try {
            String actual = hash(pin, fromHex(saltHex));
            return constantTimeEquals(expected, actual);
        } catch (Exception e) {
            return false;
        }
    }

    private static String hash(String pin, byte[] salt) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        digest.update(salt);
        return toHex(digest.digest(pin.getBytes("UTF-8")));
    }

    private static boolean constantTimeEquals(String a, String b) {
        if (a == null || b == null) return false;
        int diff = a.length() ^ b.length();
        int n = Math.min(a.length(), b.length());
        for (int i = 0; i < n; i++) diff |= a.charAt(i) ^ b.charAt(i);
        return diff == 0;
    }

    private static String toHex(byte[] bytes) {
        StringBuilder out = new StringBuilder(bytes.length * 2);
        for (byte value : bytes) out.append(String.format("%02x", value & 0xff));
        return out.toString();
    }

    private static byte[] fromHex(String value) {
        byte[] out = new byte[value.length() / 2];
        for (int i = 0; i < out.length; i++) {
            out[i] = (byte) Integer.parseInt(value.substring(i * 2, i * 2 + 2), 16);
        }
        return out;
    }
}
