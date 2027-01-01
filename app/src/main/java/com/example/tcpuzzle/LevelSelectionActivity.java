package com.example.tcpuzzle;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class LevelSelectionActivity extends AppCompatActivity {

    private static final int TOTAL_LEVELS = 7;

    private final Button[] levelButtons = new Button[TOTAL_LEVELS];
    private final TextView[] levelStatusTexts = new TextView[TOTAL_LEVELS];
    private final TextView[] levelSubtitles = new TextView[TOTAL_LEVELS];
    private TextView progressTextView;
    private GameProgressStore progressStore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_level_selection);
        progressStore = new GameProgressStore(this);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.levelSelection), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        levelButtons[0] = findViewById(R.id.level1Button);
        levelButtons[1] = findViewById(R.id.level2Button);
        levelButtons[2] = findViewById(R.id.level3Button);
        levelButtons[3] = findViewById(R.id.level4Button);
        levelButtons[4] = findViewById(R.id.level5Button);
        levelButtons[5] = findViewById(R.id.level6Button);
        levelButtons[6] = findViewById(R.id.level7Button);

        levelStatusTexts[0] = findViewById(R.id.level1StatusText);
        levelStatusTexts[1] = findViewById(R.id.level2StatusText);
        levelStatusTexts[2] = findViewById(R.id.level3StatusText);
        levelStatusTexts[3] = findViewById(R.id.level4StatusText);
        levelStatusTexts[4] = findViewById(R.id.level5StatusText);
        levelStatusTexts[5] = findViewById(R.id.level6StatusText);
        levelStatusTexts[6] = findViewById(R.id.level7StatusText);

        levelSubtitles[0] = findViewById(R.id.level1Subtitle);
        levelSubtitles[1] = findViewById(R.id.level2Subtitle);
        levelSubtitles[2] = findViewById(R.id.level3Subtitle);
        levelSubtitles[3] = findViewById(R.id.level4Subtitle);
        levelSubtitles[4] = findViewById(R.id.level5Subtitle);
        levelSubtitles[5] = findViewById(R.id.level6Subtitle);
        levelSubtitles[6] = findViewById(R.id.level7Subtitle);

        progressTextView = findViewById(R.id.progressTextView);
        Button backButton = findViewById(R.id.backButton);

        backButton.setOnClickListener(v ->
                ActivityTransitions.finishWithTransition(LevelSelectionActivity.this, android.R.anim.fade_in, android.R.anim.fade_out));

        Class<?>[] levelActivities = {
                Level1Activity.class,
                Level2Activity.class,
                Level3Activity.class,
                Level4Activity.class,
                Level5Activity.class,
                Level6Activity.class,
                Level7Activity.class
        };

        for (int i = 0; i < TOTAL_LEVELS; i++) {
            final Class<?> target = levelActivities[i];
            levelButtons[i].setOnClickListener(v ->
                    ActivityTransitions.startWithTransition(
                            LevelSelectionActivity.this,
                            new Intent(LevelSelectionActivity.this, target),
                            R.anim.slide_in_right,
                            R.anim.slide_out_left));
        }

        updateLevelButtons();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateLevelButtons();
    }

    private void updateLevelButtons() {
        int completedCount = 0;
        for (int i = 0; i < TOTAL_LEVELS; i++) {
            int level = i + 1;
            GameProgress progress = progressStore.getGameProgress(level);
            updateLevelButton(levelButtons[i], levelStatusTexts[i], levelSubtitles[i], level, true, progress);
            if (progress.isCompleted()) {
                completedCount++;
            }
        }
        progressTextView.setText(getString(R.string.progress_format, completedCount));
    }

    private void updateLevelButton(Button button, TextView statusText, TextView subtitle, int level, boolean unlocked, GameProgress progress) {
        button.setCompoundDrawablePadding(12);
        if (unlocked) {
            button.setEnabled(true);
            button.setText(getLevelTitleRes(level));
            button.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0);
        } else {
            button.setEnabled(false);
            button.setText(R.string.level_locked);
            button.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_lock, 0, 0, 0);
        }

        if (!unlocked) {
            statusText.setText(R.string.level_locked);
            statusText.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0);
            subtitle.setText("");
            return;
        }

        subtitle.setText(getLevelSubtitleRes(level));

        if (progress.isCompleted()) {
            Integer bestTime = progress.getBestTimeSeconds();
            if (bestTime != null) {
                String bestTimeStr = formatTime(bestTime);
                statusText.setText(getString(R.string.best_time_format, bestTimeStr));
            } else {
                statusText.setText(R.string.completed);
            }
            statusText.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_check, 0, 0, 0);
            statusText.setCompoundDrawablePadding(8);
        } else {
            statusText.setText(R.string.not_played);
            statusText.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0);
        }
    }

    private String formatTime(int seconds) {
        int minutes = seconds / 60;
        int secs = seconds % 60;
        return String.format("%02d:%02d", minutes, secs);
    }

    private int getLevelTitleRes(int level) {
        switch (level) {
            case 1: return R.string.game_1;
            case 2: return R.string.game_2;
            case 3: return R.string.game_3;
            case 4: return R.string.game_4;
            case 5: return R.string.game_5;
            case 6: return R.string.game_6;
            case 7: return R.string.game_7;
            default: return R.string.game_1;
        }
    }

    private int getLevelSubtitleRes(int level) {
        switch (level) {
            case 1: return R.string.level1_subtitle;
            case 2: return R.string.level2_subtitle;
            case 3: return R.string.level3_subtitle;
            case 4: return R.string.level4_subtitle;
            case 5: return R.string.level5_subtitle;
            case 6: return R.string.level6_subtitle;
            case 7: return R.string.level7_subtitle;
            default: return R.string.level1_subtitle;
        }
    }
}
