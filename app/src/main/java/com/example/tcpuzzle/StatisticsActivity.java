package com.example.tcpuzzle;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.content.SharedPreferences;
import android.widget.Button;
import android.widget.TextView;
import android.view.View;
import java.util.stream.IntStream;

public class StatisticsActivity extends AppCompatActivity {

    private SharedPreferences sharedPreferences;
    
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

        sharedPreferences = getSharedPreferences("TCPuzzleStats", MODE_PRIVATE);
        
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
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.clear();
            editor.apply();
            updateUI();
        });

        backButton.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateUI();
    }

    private void updateUI() {
        IntStream.range(0, 7).forEach(i -> {
            String levelKey = "level_" + (i + 1);
            boolean isCompleted = sharedPreferences.getBoolean(levelKey + "_completed", false);
            long fastestTime = sharedPreferences.getLong(levelKey + "_fastest_time", -1);

            if (isCompleted) {
                statusViews[i].setVisibility(View.VISIBLE);
                statusViews[i].setText(R.string.completed);
            } else {
                statusViews[i].setVisibility(View.INVISIBLE);
            }

            if (fastestTime != -1) {
                timeViews[i].setText(getResources().getQuantityString(R.plurals.seconds, (int) fastestTime, fastestTime));
            } else {
                timeViews[i].setText("---");
            }
        });
    }
}
