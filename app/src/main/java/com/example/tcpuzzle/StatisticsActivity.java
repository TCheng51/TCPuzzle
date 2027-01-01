package com.example.tcpuzzle;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.widget.Button;
import android.widget.TextView;
import android.view.View;

public class StatisticsActivity extends AppCompatActivity {

    private GameProgressStore progressStore;

    private final TextView[] statusViews = new TextView[7];
    private final TextView[] timeViews = new TextView[7];

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_statistics);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.statistics), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        progressStore = new GameProgressStore(this);

        statusViews[0] = findViewById(R.id.level1Status);
        statusViews[1] = findViewById(R.id.level2Status);
        statusViews[2] = findViewById(R.id.level3Status);
        statusViews[3] = findViewById(R.id.level4Status);
        statusViews[4] = findViewById(R.id.level5Status);
        statusViews[5] = findViewById(R.id.level6Status);
        statusViews[6] = findViewById(R.id.level7Status);

        timeViews[0] = findViewById(R.id.level1Time);
        timeViews[1] = findViewById(R.id.level2Time);
        timeViews[2] = findViewById(R.id.level3Time);
        timeViews[3] = findViewById(R.id.level4Time);
        timeViews[4] = findViewById(R.id.level5Time);
        timeViews[5] = findViewById(R.id.level6Time);
        timeViews[6] = findViewById(R.id.level7Time);

        Button resetButton = findViewById(R.id.resetButton);
        Button backButton = findViewById(R.id.backButton);

        updateUI();

        resetButton.setOnClickListener(v -> {
            progressStore.resetAllProgress();
            updateUI();
        });

        backButton.setOnClickListener(v ->
                ActivityTransitions.finishWithTransition(StatisticsActivity.this, android.R.anim.fade_in, android.R.anim.fade_out));
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateUI();
    }

    private void updateUI() {
        for (int i = 0; i < 7; i++) {
            int gameId = i + 1;
            GameProgress progress = progressStore.getGameProgress(gameId);

            if (progress.isCompleted()) {
                statusViews[i].setVisibility(View.VISIBLE);
                statusViews[i].setText(R.string.completed);
            } else {
                statusViews[i].setVisibility(View.INVISIBLE);
            }

            Integer bestTime = progress.getBestTimeSeconds();
            if (bestTime != null) {
                timeViews[i].setText(formatTime(bestTime));
            } else {
                timeViews[i].setText(R.string.no_time);
            }
        }
    }

    private String formatTime(int totalSeconds) {
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }
}
