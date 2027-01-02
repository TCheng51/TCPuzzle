package com.example.tcpuzzle;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class Level3Activity extends GameActivity {

    private static final String STATS_PREFS = "TCPuzzleStats";
    private static final int LEVEL_NUMBER = 3;

    private final CircuitConnectState state = new CircuitConnectState();
    private final CircuitTileView[] tileViews = new CircuitTileView[CircuitConnectState.CELL_COUNT];

    private GridLayout circuitGrid;
    private TextView timerText;
    private TextView movesText;
    private TextView bulbsText;

    private long startTime;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable timerRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_level3);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.level3), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        circuitGrid = findViewById(R.id.circuitGrid);
        timerText = findViewById(R.id.timerText);
        movesText = findViewById(R.id.movesText);
        bulbsText = findViewById(R.id.bulbsText);
        Button restartButton = findViewById(R.id.restartButton);
        Button backButton = findViewById(R.id.backButton);

        state.setOnLevelComplete(this::onLevelComplete);

        if (getSharedPreferences(STATS_PREFS, MODE_PRIVATE).getBoolean("level_3_in_progress", false)) {
            restoreState();
        } else {
            state.reset();
            startTime = System.currentTimeMillis();
        }

        createGrid();
        updateUI();

        restartButton.setOnClickListener(v -> restartLevel());
        backButton.setOnClickListener(v ->
                ActivityTransitions.finishWithTransition(Level3Activity.this, android.R.anim.fade_in, android.R.anim.fade_out));
    }

    private void createGrid() {
        circuitGrid.removeAllViews();
        int size = CircuitConnectState.GRID_SIZE;
        int margin = Math.round(3f * getResources().getDisplayMetrics().density);

        for (int i = 0; i < CircuitConnectState.CELL_COUNT; i++) {
            final int index = i;
            CircuitTileView tile = new CircuitTileView(this);
            GridLayout.LayoutParams params = new GridLayout.LayoutParams(
                    GridLayout.spec(i / size, 1f),
                    GridLayout.spec(i % size, 1f)
            );
            params.width = 0;
            params.height = 0;
            params.setMargins(margin, margin, margin, margin);
            tile.setLayoutParams(params);
            tile.setContentDescription(getTileDescription(i));
            tile.setOnClickListener(v -> onTileClick(index));
            tileViews[i] = tile;
            circuitGrid.addView(tile);
        }
    }

    private String getTileDescription(int index) {
        if (state.isSource(index)) {
            return getString(R.string.circuit_source_desc);
        }
        if (state.isSink(index)) {
            return getString(R.string.circuit_sink_desc);
        }
        return getString(R.string.circuit_tile_desc, (index / CircuitConnectState.GRID_SIZE) + 1,
                (index % CircuitConnectState.GRID_SIZE) + 1);
    }

    private void onTileClick(int index) {
        if (state.rotateTile(index)) {
            playMergeSound();
            updateUI();
        }
    }

    private void updateUI() {
        for (int i = 0; i < CircuitConnectState.CELL_COUNT; i++) {
            tileViews[i].setTileState(
                    state.getMask(i),
                    state.isEnergized(i),
                    state.isSource(i),
                    state.isSink(i)
            );
        }
        timerText.setText(getString(R.string.timer_text, state.getTimerSeconds()));
        movesText.setText(getString(R.string.moves_format, state.getMoveCount()));
        bulbsText.setText(getString(R.string.bulbs_format,
                state.getPoweredSinkCount(), state.getTotalSinkCount()));
    }

    private void onLevelComplete() {
        stopTimer();
        playWinSound();
        vibrateSuccess();
        saveLevelStats(LEVEL_NUMBER, startTime);
        clearSavedState();
        Toast.makeText(this, R.string.level_complete, Toast.LENGTH_LONG).show();
        handler.postDelayed(this::finish, 1000);
    }

    private void startTimer() {
        stopTimer();
        timerRunnable = new Runnable() {
            @Override
            public void run() {
                if (state.isCompleted()) {
                    return;
                }
                int elapsed = (int) Math.max(0L, (System.currentTimeMillis() - startTime) / 1000);
                state.setTimerSeconds(elapsed);
                timerText.setText(getString(R.string.timer_text, state.getTimerSeconds()));
                handler.postDelayed(this, 1000);
            }
        };
        handler.post(timerRunnable);
    }

    private void stopTimer() {
        if (timerRunnable != null) {
            handler.removeCallbacks(timerRunnable);
        }
    }

    private void restartLevel() {
        handler.removeCallbacksAndMessages(null);
        state.reset();
        startTime = System.currentTimeMillis();
        clearSavedState();
        updateUI();
        startTimer();
    }

    private void saveGameState() {
        StringBuilder sb = new StringBuilder();
        int[] masks = state.getMasks();
        for (int i = 0; i < masks.length; i++) {
            if (i > 0) {
                sb.append(",");
            }
            sb.append(masks[i]);
        }
        long elapsedMs = Math.max(0L, System.currentTimeMillis() - startTime);
        getSharedPreferences(STATS_PREFS, MODE_PRIVATE)
                .edit()
                .putBoolean("level_3_in_progress", true)
                .putString("level_3_saved_masks", sb.toString())
                .putInt("level_3_saved_moves", state.getMoveCount())
                .putLong("level_3_saved_elapsed_ms", elapsedMs)
                .apply();
    }

    private void restoreState() {
        SharedPreferences prefs = getSharedPreferences(STATS_PREFS, MODE_PRIVATE);
        String savedMasks = prefs.getString("level_3_saved_masks", null);
        long savedElapsedMs = prefs.getLong("level_3_saved_elapsed_ms", 0L);
        int savedMoves = prefs.getInt("level_3_saved_moves", 0);
        startTime = System.currentTimeMillis() - savedElapsedMs;

        if (savedMasks != null) {
            String[] parts = savedMasks.split(",", -1);
            if (parts.length == CircuitConnectState.CELL_COUNT) {
                try {
                    int[] masks = new int[CircuitConnectState.CELL_COUNT];
                    for (int i = 0; i < masks.length; i++) {
                        masks[i] = Integer.parseInt(parts[i].trim());
                    }
                    state.restoreState(masks, savedMoves, (int) (savedElapsedMs / 1000));
                    if (state.isCompleted()) {
                        state.reset();
                        startTime = System.currentTimeMillis();
                    }
                    return;
                } catch (NumberFormatException ignored) {
                    // Fall through to reset
                }
            }
        }
        state.reset();
        startTime = System.currentTimeMillis();
    }

    private void clearSavedState() {
        getSharedPreferences(STATS_PREFS, MODE_PRIVATE)
                .edit()
                .remove("level_3_in_progress")
                .remove("level_3_saved_masks")
                .remove("level_3_saved_moves")
                .remove("level_3_saved_elapsed_ms")
                .apply();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!state.isCompleted()) {
            // Re-anchor the clock so time spent in the background never counts.
            startTime = excludeBackgroundTime(startTime, false);
            startTimer();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        stopTimer();
        if (!state.isCompleted()) {
            saveGameState();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopTimer();
        handler.removeCallbacksAndMessages(null);
    }
}