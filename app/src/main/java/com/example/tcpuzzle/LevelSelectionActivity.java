package com.example.tcpuzzle;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class LevelSelectionActivity extends AppCompatActivity {

    private Button level1Button;
    private Button level2Button;
    private Button level3Button;
    private Button level4Button;
    private TextView level1StatusText;
    private TextView level2StatusText;
    private TextView level3StatusText;
    private TextView level4StatusText;
    private TextView progressTextView;
    private Button backButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_level_selection);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.levelSelection), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        level1Button = findViewById(R.id.level1Button);
        level2Button = findViewById(R.id.level2Button);
        level3Button = findViewById(R.id.level3Button);
        level4Button = findViewById(R.id.level4Button);
        level1StatusText = findViewById(R.id.level1StatusText);
        level2StatusText = findViewById(R.id.level2StatusText);
        level3StatusText = findViewById(R.id.level3StatusText);
        level4StatusText = findViewById(R.id.level4StatusText);
        progressTextView = findViewById(R.id.progressTextView);
        backButton = findViewById(R.id.backButton);

        backButton.setOnClickListener(v -> {
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        level1Button.setOnClickListener(v -> {
            startActivity(new Intent(LevelSelectionActivity.this, Level1Activity.class));
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });

        level2Button.setOnClickListener(v -> {
            startActivity(new Intent(LevelSelectionActivity.this, Level2Activity.class));
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });

        level3Button.setOnClickListener(v -> {
            startActivity(new Intent(LevelSelectionActivity.this, Level3Activity.class));
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });

        level4Button.setOnClickListener(v -> {
            startActivity(new Intent(LevelSelectionActivity.this, Level4Activity.class));
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });

        updateLevelButtons();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateLevelButtons();
    }

    private void updateLevelButtons() {
        SharedPreferences stats = getSharedPreferences("TCPuzzleStats", MODE_PRIVATE);

        // All levels are unlocked by default.
        updateLevelButton(level1Button, level1StatusText, 1, true, stats);
        updateLevelButton(level2Button, level2StatusText, 2, true, stats);
        updateLevelButton(level3Button, level3StatusText, 3, true, stats);
        updateLevelButton(level4Button, level4StatusText, 4, true, stats);

        // Feature B: Update progress indicator
        int completedCount = 0;
        if (stats.getBoolean("level_1_completed", false)) completedCount++;
        if (stats.getBoolean("level_2_completed", false)) completedCount++;
        if (stats.getBoolean("level_3_completed", false)) completedCount++;
        if (stats.getBoolean("level_4_completed", false)) completedCount++;
        progressTextView.setText(getString(R.string.progress_format, completedCount));
    }

    private void updateLevelButton(Button button, TextView statusText, int level, boolean unlocked, SharedPreferences stats) {
        button.setCompoundDrawablePadding(12);
        if (unlocked) {
            button.setEnabled(true);
            if (level == 1) {
                button.setText(R.string.level_1);
            } else if (level == 2) {
                button.setText(R.string.level_2);
            } else if (level == 3) {
                button.setText(R.string.level_3);
            } else {
                button.setText(R.string.level_4);
            }
            button.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0);
        } else {
            button.setEnabled(false);
            button.setText(R.string.level_locked);
            button.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_lock, 0, 0, 0);
        }

        if (!unlocked) {
            statusText.setText(R.string.level_locked);
            statusText.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0);
            return;
        }

        long fastestTime = stats.getLong("level_" + level + "_fastest_time", -1);
        boolean completed = stats.getBoolean("level_" + level + "_completed", false);
        if (completed) {
            statusText.setText(getString(R.string.seconds, fastestTime));
            statusText.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_check, 0, 0, 0);
            statusText.setCompoundDrawablePadding(8);
        } else {
            statusText.setText(R.string.not_completed);
            statusText.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0);
        }
    }
}
