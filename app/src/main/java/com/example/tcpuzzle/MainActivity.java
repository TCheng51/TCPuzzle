package com.example.tcpuzzle;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Button quickStartButton = findViewById(R.id.quickStartButton);
        Button settingsButton = findViewById(R.id.settingsButton);
        Button statisticsButton = findViewById(R.id.statisticsButton);

        quickStartButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, LevelSelectionActivity.class);
            ActivityTransitions.startWithTransition(MainActivity.this, intent, R.anim.slide_in_right, R.anim.slide_out_left);
        });

        settingsButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SettingsActivity.class);
            ActivityTransitions.startWithTransition(MainActivity.this, intent, android.R.anim.fade_in, android.R.anim.fade_out);
        });

        statisticsButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, StatisticsActivity.class);
            ActivityTransitions.startWithTransition(MainActivity.this, intent, android.R.anim.fade_in, android.R.anim.fade_out);
        });
    }
}
