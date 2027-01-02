package com.example.tcpuzzle;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class Level5Activity extends GameActivity {

    private static final String STATS_PREFS = "TCPuzzleStats";
    private static final int LEVEL_NUMBER = 5;

    private final SudokuState state = new SudokuState();
    private final TextView[] cellViews = new TextView[SudokuState.CELL_COUNT];

    private GridLayout sudokuGrid;
    private TextView timerText;
    private TextView movesText;
    private TextView conflictText;

    private long startTime;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable timerRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_level5);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.level5), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        sudokuGrid = findViewById(R.id.sudokuGrid);
        timerText = findViewById(R.id.timerText);
        movesText = findViewById(R.id.movesText);
        conflictText = findViewById(R.id.conflictText);
        Button resetButton = findViewById(R.id.resetButton);
        Button backButton = findViewById(R.id.backButton);

        state.setOnLevelComplete(this::onLevelComplete);

        if (getSharedPreferences(STATS_PREFS, MODE_PRIVATE).getBoolean("level_5_in_progress", false)) {
            restoreState();
        } else {
            state.reset();
            startTime = System.currentTimeMillis();
        }

        createGrid();
        setupNumberPad();
        updateUI();

        resetButton.setOnClickListener(v -> restartLevel());
        backButton.setOnClickListener(v ->
                ActivityTransitions.finishWithTransition(Level5Activity.this, android.R.anim.fade_in, android.R.anim.fade_out));
    }

    private void createGrid() {
        sudokuGrid.removeAllViews();
        float density = getResources().getDisplayMetrics().density;
        int thin = Math.round(1f * density);
        int thick = Math.round(3f * density);
        int size = SudokuState.GRID_SIZE;

        for (int i = 0; i < SudokuState.CELL_COUNT; i++) {
            final int index = i;
            int row = i / size;
            int col = i % size;

            TextView cell = new TextView(this);
            GridLayout.LayoutParams params = new GridLayout.LayoutParams(
                    GridLayout.spec(row, 1f),
                    GridLayout.spec(col, 1f)
            );
            params.width = 0;
            params.height = 0;
            params.setMargins(
                    col == 2 ? thick : thin,
                    row == 2 ? thick : thin,
                    col == 1 ? thick : thin,
                    row == 1 ? thick : thin
            );
            cell.setLayoutParams(params);
            cell.setGravity(Gravity.CENTER);
            cell.setTextSize(28f);
            cell.setClickable(true);
            cell.setFocusable(true);
            cell.setOnClickListener(v -> onCellClick(index));
            cellViews[i] = cell;
            sudokuGrid.addView(cell);
        }
    }

    private void setupNumberPad() {
        int[] padIds = {R.id.numPad1, R.id.numPad2, R.id.numPad3, R.id.numPad4};
        for (int i = 0; i < padIds.length; i++) {
            final int digit = i + 1;
            findViewById(padIds[i]).setOnClickListener(v -> onDigitInput(digit));
        }
        findViewById(R.id.eraseButton).setOnClickListener(v -> onErase());
    }

    private void onCellClick(int index) {
        if (state.selectCell(index)) {
            updateUI();
        }
    }

    private void onDigitInput(int digit) {
        if (state.setSelectedValue(digit)) {
            if (state.getConflictCount() > 0) {
                playFailSound();
                vibrateError();
            } else {
                playMergeSound();
            }
            updateUI();
        }
    }

    private void onErase() {
        if (state.eraseSelected()) {
            updateUI();
        }
    }

    private void updateUI() {
        float density = getResources().getDisplayMetrics().density;
        int selected = state.getSelectedCell();

        for (int i = 0; i < SudokuState.CELL_COUNT; i++) {
            TextView cell = cellViews[i];
            int val = state.getValue(i);
            boolean locked = state.isLocked(i);
            boolean conflict = state.hasConflict(i);
            boolean isSelected = i == selected;
            boolean related = !isSelected && state.isHighlightedWithSelection(i);

            cell.setText(val == 0 ? "" : String.valueOf(val));
            cell.setTypeface(null, locked ? Typeface.BOLD : Typeface.NORMAL);
            cell.setContentDescription(getCellDescription(i, val, locked, conflict));

            // Background color precedence: Selected > Conflict > Related > Locked > Editable
            int bgColor;
            if (isSelected && conflict) {
                bgColor = Color.parseColor("#FFCDD2");
            } else if (isSelected) {
                bgColor = Color.parseColor("#FFF59D");
            } else if (conflict) {
                bgColor = Color.parseColor("#FFEBEE");
            } else if (related) {
                bgColor = locked ? Color.parseColor("#D7E8D4") : Color.parseColor("#E8F5E9");
            } else if (locked) {
                bgColor = Color.parseColor("#E0D6CE");
            } else {
                bgColor = Color.parseColor("#FFFFFF");
            }

            // Text color
            int textColor;
            if (conflict) {
                textColor = Color.parseColor("#C62828");
            } else if (locked) {
                textColor = Color.parseColor("#1C2819");
            } else {
                textColor = Color.parseColor("#1565C0");
            }
            cell.setTextColor(textColor);

            GradientDrawable bg = new GradientDrawable();
            bg.setColor(bgColor);
            if (isSelected) {
                bg.setStroke(Math.round(3f * density), Color.parseColor("#F57F17"));
            } else if (conflict) {
                bg.setStroke(Math.round(2f * density), Color.parseColor("#D32F2F"));
            }
            cell.setBackground(bg);
        }

        timerText.setText(getString(R.string.timer_text, state.getTimerSeconds()));
        movesText.setText(getString(R.string.moves_format, state.getMoveCount()));

        int conflicts = state.getConflictCount();
        if (conflicts > 0) {
            conflictText.setText(getString(R.string.sudoku_conflicts_format, conflicts));
            conflictText.setTextColor(Color.parseColor("#C62828"));
        } else {
            conflictText.setText(getString(R.string.sudoku_filled_format,
                    state.getFilledCount(), SudokuState.CELL_COUNT));
            conflictText.setTextColor(Color.parseColor("#2E7D32"));
        }
    }

    private String getCellDescription(int index, int val, boolean locked, boolean conflict) {
        int r = (index / SudokuState.GRID_SIZE) + 1;
        int c = (index % SudokuState.GRID_SIZE) + 1;
        String valueStr = val == 0 ? getString(R.string.empty) : String.valueOf(val);
        if (conflict) {
            return getString(R.string.sudoku_cell_conflict_desc, r, c, valueStr);
        }
        if (locked) {
            return getString(R.string.sudoku_cell_locked_desc, r, c, valueStr);
        }
        return getString(R.string.sudoku_cell_desc, r, c, valueStr);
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
        int[] board = state.getBoard();
        for (int i = 0; i < board.length; i++) {
            if (i > 0) {
                sb.append(",");
            }
            sb.append(board[i]);
        }
        long elapsedMs = Math.max(0L, System.currentTimeMillis() - startTime);
        getSharedPreferences(STATS_PREFS, MODE_PRIVATE)
                .edit()
                .putBoolean("level_5_in_progress", true)
                .putString("level_5_saved_board", sb.toString())
                .putInt("level_5_saved_moves", state.getMoveCount())
                .putLong("level_5_saved_elapsed_ms", elapsedMs)
                .apply();
    }

    private void restoreState() {
        SharedPreferences prefs = getSharedPreferences(STATS_PREFS, MODE_PRIVATE);
        String savedBoard = prefs.getString("level_5_saved_board", null);
        int savedMoves = prefs.getInt("level_5_saved_moves", 0);
        long savedElapsedMs = prefs.getLong("level_5_saved_elapsed_ms", 0L);
        startTime = System.currentTimeMillis() - savedElapsedMs;

        if (savedBoard != null) {
            String[] parts = savedBoard.split(",", -1);
            if (parts.length == SudokuState.CELL_COUNT) {
                try {
                    int[] board = new int[SudokuState.CELL_COUNT];
                    for (int i = 0; i < board.length; i++) {
                        board[i] = Integer.parseInt(parts[i].trim());
                    }
                    state.restoreState(board, savedMoves, (int) (savedElapsedMs / 1000));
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
                .remove("level_5_in_progress")
                .remove("level_5_saved_board")
                .remove("level_5_saved_moves")
                .remove("level_5_saved_elapsed_ms")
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