package com.example.tcpuzzle;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class Level6Activity extends GameActivity {

    private static final String STATS_PREFS = "TCPuzzleStats";
    private static final int LEVEL_NUMBER = 6;

    private final EquationPuzzleState state = new EquationPuzzleState();

    private Button[] numSlotButtons;
    private Button[] opSlotButtons;
    private Button[] poolButtons;
    private Button undoButton;
    private TextView timerText;
    private TextView targetText;
    private TextView movesText;
    private TextView resultText;
    private TextView errorDetailText;

    private long startTime;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable timerRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_level6);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.level6), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        numSlotButtons = new Button[]{
                findViewById(R.id.numSlot0),
                findViewById(R.id.numSlot1),
                findViewById(R.id.numSlot2),
                findViewById(R.id.numSlot3)
        };
        opSlotButtons = new Button[]{
                findViewById(R.id.opSlot0),
                findViewById(R.id.opSlot1),
                findViewById(R.id.opSlot2)
        };
        poolButtons = new Button[]{
                findViewById(R.id.poolNum0),
                findViewById(R.id.poolNum1),
                findViewById(R.id.poolNum2),
                findViewById(R.id.poolNum3)
        };
        undoButton = findViewById(R.id.undoButton);
        Button clearButton = findViewById(R.id.clearButton);
        Button resetButton = findViewById(R.id.resetButton);
        Button backButton = findViewById(R.id.backButton);

        timerText = findViewById(R.id.timerText);
        targetText = findViewById(R.id.targetText);
        movesText = findViewById(R.id.movesText);
        resultText = findViewById(R.id.resultText);
        errorDetailText = findViewById(R.id.errorDetailText);

        state.setOnLevelComplete(this::onLevelComplete);

        if (getSharedPreferences(STATS_PREFS, MODE_PRIVATE).getBoolean("level_6_in_progress", false)) {
            restoreState();
        } else {
            state.reset(0);
            startTime = System.currentTimeMillis();
        }

        setupListeners(clearButton, resetButton, backButton);
        updateUI();
    }

    private void setupListeners(Button clearButton, Button resetButton, Button backButton) {
        for (int i = 0; i < numSlotButtons.length; i++) {
            final int slot = i;
            numSlotButtons[i].setOnClickListener(v -> {
                if (state.getNumberSlotPoolIndex(slot) >= 0 && state.isSelectingNumberSlot()
                        && state.getSelectedSlotIndex() == slot) {
                    state.clearNumberSlot(slot);
                } else if (state.getNumberSlotPoolIndex(slot) >= 0) {
                    state.clearNumberSlot(slot);
                } else {
                    state.selectNumberSlot(slot);
                }
                updateUI();
            });
        }

        for (int i = 0; i < opSlotButtons.length; i++) {
            final int slot = i;
            opSlotButtons[i].setOnClickListener(v -> {
                if (state.getOpSlot(slot) != EquationPuzzleState.OP_NONE) {
                    state.clearOpSlot(slot);
                } else {
                    state.selectOpSlot(slot);
                }
                updateUI();
            });
        }

        for (int i = 0; i < poolButtons.length; i++) {
            final int poolIdx = i;
            poolButtons[i].setOnClickListener(v -> {
                if (state.placeNumberFromPool(poolIdx)) {
                    playMergeSound();
                    updateUI();
                }
            });
        }

        findViewById(R.id.opAddButton).setOnClickListener(v -> onOperatorClick(EquationPuzzleState.OP_ADD));
        findViewById(R.id.opSubButton).setOnClickListener(v -> onOperatorClick(EquationPuzzleState.OP_SUB));
        findViewById(R.id.opMulButton).setOnClickListener(v -> onOperatorClick(EquationPuzzleState.OP_MUL));
        findViewById(R.id.opDivButton).setOnClickListener(v -> onOperatorClick(EquationPuzzleState.OP_DIV));

        undoButton.setOnClickListener(v -> {
            if (state.undo()) {
                updateUI();
            }
        });

        clearButton.setOnClickListener(v -> {
            state.clearAllSlots();
            updateUI();
        });

        resetButton.setOnClickListener(v -> restartLevel());

        backButton.setOnClickListener(v ->
                ActivityTransitions.finishWithTransition(Level6Activity.this, android.R.anim.fade_in, android.R.anim.fade_out));
    }

    private void onOperatorClick(char op) {
        if (state.placeOperator(op)) {
            EquationPuzzleState.EvalResult eval = state.evaluate();
            if (eval.status == EquationPuzzleState.EvalStatus.DIVISION_BY_ZERO
                    || eval.status == EquationPuzzleState.EvalStatus.NON_INTEGER_DIVISION) {
                playFailSound();
                vibrateError();
            } else {
                playMergeSound();
            }
            updateUI();
        }
    }

    private void updateUI() {
        int[] pool = state.getNumberPool();
        EquationPuzzleState.EvalResult eval = state.evaluate();

        targetText.setText(getString(R.string.equation_target_format, state.getTarget()));
        timerText.setText(getString(R.string.timer_text, state.getTimerSeconds()));
        movesText.setText(getString(R.string.moves_format, state.getMoveCount()));

        // Number slots
        for (int i = 0; i < numSlotButtons.length; i++) {
            Integer val = state.getNumberSlotValue(i);
            boolean selected = !state.isCompleted() && state.isSelectingNumberSlot() && state.getSelectedSlotIndex() == i;
            numSlotButtons[i].setText(val != null ? String.valueOf(val) : "?");
            numSlotButtons[i].setTextColor(val != null ? Color.parseColor("#1B4D2E") : Color.parseColor("#757575"));
            numSlotButtons[i].setBackground(createSlotBackground(
                    selected,
                    false,
                    val != null ? Color.parseColor("#E8F5E9") : Color.parseColor("#FFFFFF")
            ));
        }

        // Operator slots
        for (int i = 0; i < opSlotButtons.length; i++) {
            char op = state.getOpSlot(i);
            boolean filled = op != EquationPuzzleState.OP_NONE;
            boolean selected = !state.isCompleted() && !state.isSelectingNumberSlot() && state.getSelectedSlotIndex() == i;
            boolean isError = eval.errorOpIndex == i;
            opSlotButtons[i].setText(filled ? EquationPuzzleState.formatOperator(op) : "?");
            opSlotButtons[i].setTextColor(isError
                    ? Color.parseColor("#B71C1C")
                    : (filled ? Color.parseColor("#3E2723") : Color.parseColor("#757575")));
            opSlotButtons[i].setBackground(createSlotBackground(
                    selected,
                    isError,
                    isError ? Color.parseColor("#FFEBEE")
                            : (filled ? Color.parseColor("#EFEBE9") : Color.parseColor("#FFFFFF"))
            ));
        }

        // Number pool chips
        for (int i = 0; i < poolButtons.length; i++) {
            boolean used = state.isPoolIndexUsed(i);
            poolButtons[i].setText(String.valueOf(pool[i]));
            poolButtons[i].setEnabled(!used && !state.isCompleted());
            poolButtons[i].setAlpha(used ? 0.35f : 1f);
        }

        undoButton.setEnabled(state.canUndo());
        undoButton.setAlpha(state.canUndo() ? 1f : 0.5f);

        // Result feedback
        if (eval.status == EquationPuzzleState.EvalStatus.INCOMPLETE) {
            resultText.setText(R.string.equation_result_incomplete);
            resultText.setTextColor(Color.parseColor("#3E4E3A"));
            resultText.setBackground(createResultBackground(Color.parseColor("#F1F8E9"), Color.parseColor("#C8E6C9")));
            errorDetailText.setVisibility(View.GONE);
        } else if (eval.status == EquationPuzzleState.EvalStatus.DIVISION_BY_ZERO) {
            resultText.setText(R.string.equation_error_div_zero);
            resultText.setTextColor(Color.parseColor("#B71C1C"));
            resultText.setBackground(createResultBackground(Color.parseColor("#FFEBEE"), Color.parseColor("#E53935")));
            errorDetailText.setText(eval.errorDetail);
            errorDetailText.setVisibility(View.VISIBLE);
        } else if (eval.status == EquationPuzzleState.EvalStatus.NON_INTEGER_DIVISION) {
            resultText.setText(R.string.equation_error_non_integer);
            resultText.setTextColor(Color.parseColor("#B71C1C"));
            resultText.setBackground(createResultBackground(Color.parseColor("#FFEBEE"), Color.parseColor("#E53935")));
            errorDetailText.setText(eval.errorDetail);
            errorDetailText.setVisibility(View.VISIBLE);
        } else if (eval.value != null && eval.value == state.getTarget()) {
            resultText.setText(getString(R.string.equation_result_match, eval.value));
            resultText.setTextColor(Color.parseColor("#1B4D2E"));
            resultText.setBackground(createResultBackground(Color.parseColor("#C8E6C9"), Color.parseColor("#2E7D32")));
            errorDetailText.setVisibility(View.GONE);
        } else {
            resultText.setText(getString(R.string.equation_result_value, eval.value));
            resultText.setTextColor(Color.parseColor("#5D4037"));
            resultText.setBackground(createResultBackground(Color.parseColor("#FFF8E1"), Color.parseColor("#FFB300")));
            errorDetailText.setVisibility(View.GONE);
        }
    }

    private GradientDrawable createSlotBackground(boolean selected, boolean isError, int fillColor) {
        float density = getResources().getDisplayMetrics().density;
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setCornerRadius(10f * density);
        drawable.setColor(fillColor);
        if (isError) {
            drawable.setStroke(Math.round(3f * density), Color.parseColor("#D32F2F"));
        } else if (selected) {
            drawable.setStroke(Math.round(3f * density), Color.parseColor("#F57F17"));
        } else {
            drawable.setStroke(Math.round(1.5f * density), Color.parseColor("#81C784"));
        }
        return drawable;
    }

    private GradientDrawable createResultBackground(int fillColor, int strokeColor) {
        float density = getResources().getDisplayMetrics().density;
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setCornerRadius(12f * density);
        drawable.setColor(fillColor);
        drawable.setStroke(Math.round(2f * density), strokeColor);
        return drawable;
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
        state.reset(0);
        startTime = System.currentTimeMillis();
        clearSavedState();
        updateUI();
        startTimer();
    }

    private void saveGameState() {
        StringBuilder numSb = new StringBuilder();
        int[] indices = state.getNumberSlotPoolIndices();
        for (int i = 0; i < indices.length; i++) {
            if (i > 0) {
                numSb.append(",");
            }
            numSb.append(indices[i]);
        }
        StringBuilder opSb = new StringBuilder();
        char[] ops = state.getOpSlots();
        for (char op : ops) {
            opSb.append(op == EquationPuzzleState.OP_NONE ? '_' : op);
        }
        long elapsedMs = Math.max(0L, System.currentTimeMillis() - startTime);
        getSharedPreferences(STATS_PREFS, MODE_PRIVATE)
                .edit()
                .putBoolean("level_6_in_progress", true)
                .putInt("level_6_saved_puzzle_index", state.getPuzzleIndex())
                .putString("level_6_saved_nums", numSb.toString())
                .putString("level_6_saved_ops", opSb.toString())
                .putInt("level_6_saved_moves", state.getMoveCount())
                .putLong("level_6_saved_elapsed_ms", elapsedMs)
                .apply();
    }

    private void restoreState() {
        SharedPreferences prefs = getSharedPreferences(STATS_PREFS, MODE_PRIVATE);
        int puzzleIndex = prefs.getInt("level_6_saved_puzzle_index", 0);
        String numsStr = prefs.getString("level_6_saved_nums", null);
        String opsStr = prefs.getString("level_6_saved_ops", null);
        int savedMoves = prefs.getInt("level_6_saved_moves", 0);
        long savedElapsedMs = prefs.getLong("level_6_saved_elapsed_ms", 0L);
        startTime = System.currentTimeMillis() - savedElapsedMs;

        int[] numIndices = {-1, -1, -1, -1};
        if (numsStr != null) {
            String[] parts = numsStr.split(",", -1);
            if (parts.length == EquationPuzzleState.NUMBER_SLOT_COUNT) {
                try {
                    for (int i = 0; i < parts.length; i++) {
                        numIndices[i] = Integer.parseInt(parts[i].trim());
                    }
                } catch (NumberFormatException ignored) {
                    // Use defaults
                }
            }
        }
        char[] ops = {EquationPuzzleState.OP_NONE, EquationPuzzleState.OP_NONE, EquationPuzzleState.OP_NONE};
        if (opsStr != null && opsStr.length() == EquationPuzzleState.OP_SLOT_COUNT) {
            for (int i = 0; i < ops.length; i++) {
                char c = opsStr.charAt(i);
                ops[i] = c == '_' ? EquationPuzzleState.OP_NONE : c;
            }
        }
        state.restoreState(puzzleIndex, numIndices, ops, savedMoves, (int) (savedElapsedMs / 1000));
        if (state.isCompleted()) {
            state.reset(0);
            startTime = System.currentTimeMillis();
        }
    }

    private void clearSavedState() {
        getSharedPreferences(STATS_PREFS, MODE_PRIVATE)
                .edit()
                .remove("level_6_in_progress")
                .remove("level_6_saved_puzzle_index")
                .remove("level_6_saved_nums")
                .remove("level_6_saved_ops")
                .remove("level_6_saved_moves")
                .remove("level_6_saved_elapsed_ms")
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
