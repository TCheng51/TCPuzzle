package com.example.tcpuzzle;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.Toast;

import java.util.Arrays;
import java.util.stream.IntStream;

public class Level2Activity extends GameActivity {

    private GridLayout puzzleGrid;
    private Board board = new Board();
    private final Button[] buttons = new Button[9];
    private long startTime;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean isLevelWon = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        androidx.activity.EdgeToEdge.enable(this);
        setContentView(R.layout.activity_level2);
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.level2), (v, insets) -> {
            androidx.core.graphics.Insets systemBars = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        puzzleGrid = findViewById(R.id.puzzleGrid);
        Button shuffleButton = findViewById(R.id.shuffleButton);
        Button restartButton = findViewById(R.id.restartButton);
        Button backButton = findViewById(R.id.backButton);

        if (getSharedPreferences("TCPuzzleStats", MODE_PRIVATE).getBoolean("level_2_in_progress", false)) {
            restoreState();
        } else {
            board.reset();
            board.shuffle();
            startTime = System.currentTimeMillis();
        }

        createButtons();
        shuffleButton.setOnClickListener(v -> shuffleBoard());
        restartButton.setOnClickListener(v -> restartLevel());
        backButton.setOnClickListener(v -> {
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });
    }

    private void createButtons() {
        puzzleGrid.removeAllViews();
        IntStream.range(0, 9).forEach(i -> {
            Button btn = new Button(this);
            GridLayout.LayoutParams params = new GridLayout.LayoutParams(
                    GridLayout.spec(i / 3, 1f),
                    GridLayout.spec(i % 3, 1f)
            );
            params.width = 0;
            params.height = 0;
            params.setMargins(6, 6, 6, 6);
            btn.setLayoutParams(params);
            btn.setPadding(0, 0, 0, 0);
            btn.setTextSize(28);
            btn.setTypeface(btn.getTypeface(), android.graphics.Typeface.BOLD);
            btn.setTextColor(android.graphics.Color.WHITE);
            btn.setOnClickListener(v -> onTileClick(i));
            buttons[i] = btn;
            puzzleGrid.addView(btn);
        });
        updateButtons();
    }

    private void onTileClick(int pos) {
        if (isLevelWon) {
            return;
        }
        if (board.move(pos)) {
            updateButtons();
            checkWin();
        }
    }

    private void updateButtons() {
        IntStream.range(0, 9).forEach(i -> {
            if (board.getTile(i) == 0) {
                buttons[i].setText("");
                buttons[i].setBackgroundColor(android.graphics.Color.TRANSPARENT);
                buttons[i].setEnabled(false);
            } else {
                buttons[i].setText(getString(R.string.number, board.getTile(i)));
                buttons[i].setBackgroundResource(R.drawable.circular_button);
                buttons[i].setEnabled(true);
            }
        });
    }

    private void shuffleBoard() {
        if (isLevelWon) {
            return;
        }
        board.shuffle();
        updateButtons();
    }

    private void checkWin() {
        if (board.isWon()) {
            isLevelWon = true;
            playWinSound();
            vibrateSuccess();
            Toast.makeText(this, R.string.you_won, Toast.LENGTH_LONG).show();
            saveStats();
            clearSavedState();
            // Add 1-second delay before returning
            handler.postDelayed(this::finish, 1000);
        }
    }

    private void saveStats() {
        long endTime = System.currentTimeMillis();
        long timeTakenSeconds = (endTime - startTime) / 1000;

        SharedPreferences sharedPreferences = getSharedPreferences("TCPuzzleStats", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();

        String levelKey = "level_2";
        editor.putBoolean(levelKey + "_completed", true);

        long fastestTime = sharedPreferences.getLong(levelKey + "_fastest_time", -1);
        if (fastestTime == -1 || timeTakenSeconds < fastestTime) {
            editor.putLong(levelKey + "_fastest_time", timeTakenSeconds);
        }

        editor.apply();

        // Bug 6: Show unlock toast for next level
        Toast.makeText(this, getString(R.string.level_unlock_toast, 2, 3), Toast.LENGTH_SHORT).show();
    }

    // --- Mid-game save / restore ---

    private void saveGameState() {
        SharedPreferences prefs = getSharedPreferences("TCPuzzleStats", MODE_PRIVATE);
        StringBuilder sb = new StringBuilder();
        int[] tiles = board.getTiles();
        for (int i = 0; i < tiles.length; i++) {
            if (i > 0) {
                sb.append(",");
            }
            sb.append(tiles[i]);
        }
        prefs.edit()
                .putBoolean("level_2_in_progress", true)
                .putString("level_2_saved_board", sb.toString())
                .putInt("level_2_saved_empty", board.getEmptyPos())
                .putLong("level_2_saved_start_time", startTime)
                .apply();
    }

    private void restoreState() {
        SharedPreferences prefs = getSharedPreferences("TCPuzzleStats", MODE_PRIVATE);
        startTime = prefs.getLong("level_2_saved_start_time", System.currentTimeMillis());
        String boardStr = prefs.getString("level_2_saved_board", null);
        if (boardStr == null) {
            board.reset();
            board.shuffle();
            return;
        }
        String[] parts = boardStr.split(",", -1);
        int[] tiles = new int[9];
        for (int i = 0; i < tiles.length; i++) {
            tiles[i] = Integer.parseInt(parts[i].trim());
        }
        board.setState(tiles, prefs.getInt("level_2_saved_empty", 8));
    }

    private void clearSavedState() {
        SharedPreferences prefs = getSharedPreferences("TCPuzzleStats", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.remove("level_2_in_progress");
        editor.remove("level_2_saved_board");
        editor.remove("level_2_saved_empty");
        editor.remove("level_2_saved_start_time");
        editor.apply();
    }

    private void restartLevel() {
        handler.removeCallbacksAndMessages(null);
        isLevelWon = false;
        board.reset();
        board.shuffle();
        updateButtons();
        startTime = System.currentTimeMillis();
        clearSavedState();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (!isLevelWon) {
            saveGameState();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }
}
