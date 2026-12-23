package com.example.tcpuzzle;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.stream.IntStream;

import android.view.View;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class Level3Activity extends GameActivity {

    private GridLayout mazeGrid;
    private TextView timerText;
    private final View[] cells = new View[64];
    private boolean[] walls;
    private int playerPos;
    private static final int GRID_SIZE = MazeGenerator.GRID_SIZE;
    private static final int START_POS = MazeGenerator.START_POS;
    private static final int END_POS = MazeGenerator.END_POS;

    private long startTime;
    private long pausedAt = 0L;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable timerRunnable;
    private boolean paused;
    private boolean isLevelWon = false;
    private Button pauseButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_level3);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.level3), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mazeGrid = findViewById(R.id.mazeGrid);
        timerText = findViewById(R.id.timerText);
        Button upButton = findViewById(R.id.upButton);
        Button downButton = findViewById(R.id.downButton);
        Button leftButton = findViewById(R.id.leftButton);
        Button rightButton = findViewById(R.id.rightButton);
        pauseButton = findViewById(R.id.pauseButton);
        Button backButton = findViewById(R.id.backButton);
        Button restartButton = findViewById(R.id.restartButton);

        if (getSharedPreferences("TCPuzzleStats", MODE_PRIVATE).getBoolean("level_3_in_progress", false)) {
            restoreState();
        } else {
            initializeMaze();
            startTime = System.currentTimeMillis();
        }

        upButton.setOnClickListener(v -> movePlayer(-GRID_SIZE));
        downButton.setOnClickListener(v -> movePlayer(GRID_SIZE));
        leftButton.setOnClickListener(v -> movePlayer(-1));
        rightButton.setOnClickListener(v -> movePlayer(1));
        pauseButton.setOnClickListener(v -> togglePause());
        restartButton.setOnClickListener(v -> restartLevel());
        backButton.setOnClickListener(v -> {
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        startTimer();
    }

    private void initializeMaze() {
        walls = MazeGenerator.generateMaze();
        playerPos = START_POS;
        renderMaze();
    }

    private void renderMaze() {
        mazeGrid.removeAllViews();

        IntStream.range(0, 64).forEach(i -> {
            View cell = new View(this);
            GridLayout.LayoutParams params = new GridLayout.LayoutParams(
                    GridLayout.spec(i / GRID_SIZE, 1f),
                    GridLayout.spec(i % GRID_SIZE, 1f)
            );
            params.width = 0;
            params.height = 0;
            cell.setLayoutParams(params);

            if (walls[i]) {
                cell.setBackgroundResource(R.color.nature_green_dark);
            } else {
                cell.setBackgroundResource(R.color.nature_bg_light);
            }

            if (i == START_POS) {
                cell.setBackgroundResource(R.color.nature_blue_primary); // Start (Water)
            } else if (i == END_POS) {
                cell.setBackgroundResource(R.color.nature_yellow_primary);   // End (Sun/Flower)
            }

            cells[i] = cell;
            mazeGrid.addView(cell);
        });

        updatePlayerDisplay();
    }

    private void movePlayer(int delta) {
        if (paused || isLevelWon) {
            return;
        }
        int newPos = playerPos + delta;

        // Check bounds
        if (newPos < 0 || newPos >= 64) {
            return;
        }

        // Check row wrapping for left/right
        if (delta == 1 && playerPos % GRID_SIZE == 7) {
            return;
        }
        if (delta == -1 && playerPos % GRID_SIZE == 0) {
            return;
        }

        // Check walls
        if (walls[newPos]) {
            return;
        }

        // Update position
        int oldPos = playerPos;
        playerPos = newPos;

        updateCellColor(oldPos);
        updatePlayerDisplay();
        checkWin();
    }

    private void updateCellColor(int pos) {
        if (pos == START_POS) {
            cells[pos].setBackgroundResource(R.color.nature_blue_primary);
        } else if (pos == END_POS) {
            cells[pos].setBackgroundResource(R.color.nature_yellow_primary);
        } else {
            cells[pos].setBackgroundResource(R.color.nature_bg_light);
        }
    }

    private void updatePlayerDisplay() {
        cells[playerPos].setBackgroundResource(R.drawable.ic_leaf);
    }

    private void checkWin() {
        if (playerPos == END_POS) {
            isLevelWon = true;
            stopTimer();
            playWinSound();
            vibrateSuccess();
            Toast.makeText(this, R.string.level_complete, Toast.LENGTH_LONG).show();
            saveStats();
            clearSavedState();
            // Add 1-second delay before returning
            handler.postDelayed(this::finish, 1000);
        }
    }

    private void startTimer() {
        stopTimer();
        timerRunnable = new Runnable() {
            @Override
            public void run() {
                long elapsedSeconds = Math.max(0L, (System.currentTimeMillis() - startTime) / 1000);
                timerText.setText(getString(R.string.timer_text, elapsedSeconds));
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

    private void togglePause() {
        if (isLevelWon) {
            return;
        }
        if (paused) {
            paused = false;
            if (pausedAt > 0L) {
                startTime += System.currentTimeMillis() - pausedAt;
                pausedAt = 0L;
            }
            startTimer();
            // Bug 2 fix: resuming game - button should show "Pause"
            pauseButton.setText(R.string.pause);
            pauseButton.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_pause, 0, 0, 0);
        } else {
            paused = true;
            pausedAt = System.currentTimeMillis();
            stopTimer();
            // Bug 2 fix: pausing game - button should show "Resume"
            pauseButton.setText(R.string.resume);
            pauseButton.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_play, 0, 0, 0);
            Toast.makeText(this, R.string.paused, Toast.LENGTH_SHORT).show();
        }
    }

    private void saveStats() {
        long endTime = System.currentTimeMillis();
        long timeTakenSeconds = (endTime - startTime) / 1000;

        SharedPreferences sharedPreferences = getSharedPreferences("TCPuzzleStats", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();

        String levelKey = "level_3";
        editor.putBoolean(levelKey + "_completed", true);

        long fastestTime = sharedPreferences.getLong(levelKey + "_fastest_time", -1);
        if (fastestTime == -1 || timeTakenSeconds < fastestTime) {
            editor.putLong(levelKey + "_fastest_time", timeTakenSeconds);
        }

        editor.apply();

        // Bug 6: Show unlock toast for next level
        Toast.makeText(this, getString(R.string.level_unlock_toast, 3, 4), Toast.LENGTH_SHORT).show();
    }

    // --- Mid-game save / restore ---

    private void saveGameState() {
        StringBuilder wallSb = new StringBuilder();
        if (walls != null) {
            for (boolean w : walls) {
                wallSb.append(w ? '1' : '0');
            }
        }
        long elapsed = paused && pausedAt > 0L
                ? pausedAt - startTime
                : System.currentTimeMillis() - startTime;
        getSharedPreferences("TCPuzzleStats", MODE_PRIVATE)
                .edit()
                .putBoolean("level_3_in_progress", true)
                .putInt("level_3_saved_player_pos", playerPos)
                .putString("level_3_saved_walls", wallSb.toString())
                .putLong("level_3_saved_elapsed_ms", Math.max(0L, elapsed))
                .apply();
    }

    private void restoreState() {
        SharedPreferences prefs = getSharedPreferences("TCPuzzleStats", MODE_PRIVATE);
        String savedWalls = prefs.getString("level_3_saved_walls", null);
        if (savedWalls != null && savedWalls.length() == MazeGenerator.GRID_CELLS) {
            walls = new boolean[MazeGenerator.GRID_CELLS];
            for (int i = 0; i < MazeGenerator.GRID_CELLS; i++) {
                walls[i] = savedWalls.charAt(i) == '1';
            }
            playerPos = prefs.getInt("level_3_saved_player_pos", START_POS);
            if (playerPos < 0 || playerPos >= MazeGenerator.GRID_CELLS || walls[playerPos]) {
                playerPos = START_POS;
                walls[playerPos] = false;
            }
            if (!MazeGenerator.isSolvable(walls, playerPos, END_POS)) {
                walls = MazeGenerator.generateMaze();
                playerPos = START_POS;
            }
        } else {
            walls = MazeGenerator.generateMaze();
            playerPos = START_POS;
        }
        long savedElapsedMs = prefs.getLong("level_3_saved_elapsed_ms", 0L);
        startTime = System.currentTimeMillis() - savedElapsedMs;
        renderMaze();
    }

    private void clearSavedState() {
        SharedPreferences prefs = getSharedPreferences("TCPuzzleStats", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.remove("level_3_in_progress");
        editor.remove("level_3_saved_player_pos");
        editor.remove("level_3_saved_walls");
        editor.remove("level_3_saved_elapsed_ms");
        editor.apply();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!paused && !isLevelWon) {
            startTimer();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        stopTimer(); // Bug 1: stop timer when app goes to background
        if (!isLevelWon) {
            saveGameState();
        }
    }

    private void restartLevel() {
        // Reset player position and regenerate maze
        handler.removeCallbacksAndMessages(null);
        isLevelWon = false;
        stopTimer();
        initializeMaze();
        startTime = System.currentTimeMillis();
        paused = false;
        pausedAt = 0L;
        pauseButton.setText(R.string.pause);
        pauseButton.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_pause, 0, 0, 0);
        startTimer();
        clearSavedState();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopTimer();
        handler.removeCallbacksAndMessages(null);
    }
}
