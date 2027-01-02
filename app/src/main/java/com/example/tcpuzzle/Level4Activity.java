package com.example.tcpuzzle;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.Toast;

import java.util.stream.IntStream;

public class Level4Activity extends GameActivity {

    private GridLayout puzzleGrid;
    private Board board = new Board();
    private final Button[] buttons = new Button[9];
    private long startTime;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean isLevelWon = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_level4);
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.level4), (v, insets) -> {
            androidx.core.graphics.Insets systemBars = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        puzzleGrid = findViewById(R.id.puzzleGrid);
        Button shuffleButton = findViewById(R.id.shuffleButton);
        Button restartButton = findViewById(R.id.restartButton);
        Button backButton = findViewById(R.id.backButton);

        if (getSharedPreferences("TCPuzzleStats", MODE_PRIVATE).getBoolean("level_4_in_progress", false)) {
            restoreState();
        } else {
            board.reset();
            board.shuffle();
            startTime = System.currentTimeMillis();
        }

        createButtons();
        shuffleButton.setOnClickListener(v -> shuffleBoard());
        restartButton.setOnClickListener(v -> restartLevel());
        backButton.setOnClickListener(v ->
                ActivityTransitions.finishWithTransition(Level4Activity.this, android.R.anim.fade_in, android.R.anim.fade_out));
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
        saveLevelStats(4, startTime);
        Toast.makeText(this, getString(R.string.level_unlock_toast, 4, 5), Toast.LENGTH_SHORT).show();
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
                .putBoolean("level_4_in_progress", true)
                .putString("level_4_saved_board", sb.toString())
                .putInt("level_4_saved_empty", board.getEmptyPos())
                .putLong("level_4_saved_elapsed_ms", Math.max(0L, System.currentTimeMillis() - startTime))
                .apply();
    }

    private void restoreState() {
        SharedPreferences prefs = getSharedPreferences("TCPuzzleStats", MODE_PRIVATE);
        long now = System.currentTimeMillis();
        if (prefs.contains("level_4_saved_elapsed_ms")) {
            startTime = now - prefs.getLong("level_4_saved_elapsed_ms", 0L);
        } else if (prefs.contains("level_4_saved_start_time")) {
            // Legacy saves stored the absolute start time.
            startTime = prefs.getLong("level_4_saved_start_time", now);
        } else {
            startTime = now;
        }

        int[] tiles = parseSavedBoard(prefs.getString("level_4_saved_board", null));
        int emptyPos = prefs.getInt("level_4_saved_empty", 8);
        if (tiles == null || emptyPos < 0 || emptyPos >= tiles.length || tiles[emptyPos] != 0
                || !hasValidTileSet(tiles) || !hasEvenInversions(tiles)) {
            // Corrupt or unsolvable save: fall back to a fresh shuffled board.
            board.reset();
            board.shuffle();
            return;
        }
        board.setState(tiles, emptyPos);
    }

    /** Parses the saved board string, returning null for any malformed content. */
    private static int[] parseSavedBoard(String boardStr) {
        if (boardStr == null) {
            return null;
        }
        String[] parts = boardStr.split(",", -1);
        if (parts.length != 9) {
            return null;
        }
        int[] tiles = new int[9];
        try {
            for (int i = 0; i < tiles.length; i++) {
                tiles[i] = Integer.parseInt(parts[i].trim());
            }
        } catch (NumberFormatException e) {
            return null;
        }
        return tiles;
    }

    /** Returns true when the tiles are a permutation of 0..8 with exactly one blank. */
    private static boolean hasValidTileSet(int[] tiles) {
        boolean[] seen = new boolean[9];
        int blanks = 0;
        for (int tile : tiles) {
            if (tile < 0 || tile > 8) {
                return false;
            }
            if (tile == 0) {
                blanks++;
            } else if (seen[tile]) {
                return false;
            } else {
                seen[tile] = true;
            }
        }
        return blanks == 1;
    }

    /** A 3x3 board is solvable iff its inversion count (excluding the blank) is even. */
    private static boolean hasEvenInversions(int[] tiles) {
        int inversions = 0;
        for (int i = 0; i < tiles.length; i++) {
            if (tiles[i] == 0) {
                continue;
            }
            for (int j = i + 1; j < tiles.length; j++) {
                if (tiles[j] != 0 && tiles[i] > tiles[j]) {
                    inversions++;
                }
            }
        }
        return inversions % 2 == 0;
    }

    private void clearSavedState() {
        SharedPreferences prefs = getSharedPreferences("TCPuzzleStats", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.remove("level_4_in_progress");
        editor.remove("level_4_saved_board");
        editor.remove("level_4_saved_empty");
        editor.remove("level_4_saved_elapsed_ms");
        editor.remove("level_4_saved_start_time");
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
    protected void onResume() {
        super.onResume();
        // Time spent in the background must not count toward this game's timer.
        startTime = excludeBackgroundTime(startTime, false);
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