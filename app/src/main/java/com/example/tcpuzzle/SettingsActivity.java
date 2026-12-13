package com.example.tcpuzzle;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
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
    private Spinner difficultySpinner;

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
        difficultySpinner = findViewById(R.id.difficultySpinner);
        Button backButton = findViewById(R.id.backButton);

        SharedPreferences settings = getSharedPreferences("TCPuzzleSettings", MODE_PRIVATE);

        soundSwitch.setChecked(settings.getBoolean("sound_enabled", true));
        vibrationSwitch.setChecked(settings.getBoolean("vibration_enabled", true));
        themeSwitch.setChecked(settings.getBoolean("theme_night", false));

        ArrayAdapter<String> difficultyAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item,
                new String[]{getString(R.string.difficulty_easy), getString(R.string.difficulty_normal), getString(R.string.difficulty_hard)});
        difficultyAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        difficultySpinner.setAdapter(difficultyAdapter);
        difficultySpinner.setSelection(settings.getInt("difficulty", 1), false);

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

        difficultySpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                settings.edit().putInt("difficulty", position).apply();
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
            }
        });

        backButton.setOnClickListener(v -> finish());
    }
}
