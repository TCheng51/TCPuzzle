package com.example.tcpuzzle;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.widget.SwitchCompat;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class SettingsActivity extends AppCompatActivity {

    private SwitchCompat soundSwitch;
    private SwitchCompat vibrationSwitch;
    private SwitchCompat themeSwitch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_settings);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.settings), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        soundSwitch = findViewById(R.id.soundSwitch);
        vibrationSwitch = findViewById(R.id.vibrationSwitch);
        themeSwitch = findViewById(R.id.themeSwitch);
        Button backButton = findViewById(R.id.backButton);

        SharedPreferences settings = getSharedPreferences("TCPuzzleSettings", MODE_PRIVATE);

        soundSwitch.setChecked(settings.getBoolean("sound_enabled", true));
        vibrationSwitch.setChecked(settings.getBoolean("vibration_enabled", true));
        themeSwitch.setChecked(settings.getBoolean("theme_night", false));

        soundSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            settings.edit().putBoolean("sound_enabled", isChecked).apply();
        });

        vibrationSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            settings.edit().putBoolean("vibration_enabled", isChecked).apply();
        });

        themeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            settings.edit().putBoolean("theme_night", isChecked).apply();
            int mode = isChecked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO;
            AppCompatDelegate.setDefaultNightMode(mode);
            recreate();
        });

        backButton.setOnClickListener(v -> finish());
    }
}
