package com.example.tcpuzzle;

import android.app.Application;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

/**
 * Applies the saved theme preference at process startup.
 *
 * {@link AppCompatDelegate#setDefaultNightMode(int)} only lives for the current
 * process, so the choice made in SettingsActivity must be re-applied here —
 * otherwise the dark theme silently reverts to the system default after every
 * app restart even though the switch still shows it as enabled.
 */
public class TcpuzzleApp extends Application {

    private static final String SETTINGS_PREFS = "TCPuzzleSettings";
    private static final String KEY_THEME_NIGHT = "theme_night";

    @Override
    public void onCreate() {
        super.onCreate();
        SharedPreferences settings = getSharedPreferences(SETTINGS_PREFS, MODE_PRIVATE);
        boolean night = settings.getBoolean(KEY_THEME_NIGHT, false);
        AppCompatDelegate.setDefaultNightMode(
                night ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
    }
}
