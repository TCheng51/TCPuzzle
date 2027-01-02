package com.example.tcpuzzle;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;

public class Level7Activity extends GameActivity {

    private LogicPuzzle.Puzzle currentPuzzle;
    private Spinner[] personSpinners;
    private TextView[] clueViews;
    private TextView storyTextView;
    private TextView hintTextView;
    private Button submitButton;
    private Button hintButton;
    private Button backButton;
    private int hintsShown;
    private long startTime;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean isLevelWon = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_level7);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.level7), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        personSpinners = new Spinner[]{
                findViewById(R.id.amySpinner),
                findViewById(R.id.benSpinner),
                findViewById(R.id.codySpinner),
                findViewById(R.id.danaSpinner)
        };
        clueViews = new TextView[]{
                findViewById(R.id.clue1),
                findViewById(R.id.clue2),
                findViewById(R.id.clue3),
                findViewById(R.id.clue4)
        };
        storyTextView = findViewById(R.id.storyTextView);
        hintTextView = findViewById(R.id.hintTextView);
        submitButton = findViewById(R.id.submitButton);
        hintButton = findViewById(R.id.hintButton);
        backButton = findViewById(R.id.backButton);
        Button restartButton = findViewById(R.id.restartButton);

        if (getSharedPreferences("TCPuzzleStats", MODE_PRIVATE).getBoolean("level_7_in_progress", false)) {
            restoreState();
        } else {
            currentPuzzle = LogicPuzzle.randomPuzzle();
            loadPuzzle();
            setupSpinners();
            startTime = System.currentTimeMillis();
        }

        submitButton.setOnClickListener(v -> checkSolution());
        hintButton.setOnClickListener(v -> showHint());
        restartButton.setOnClickListener(v -> restartLevel());
        backButton.setOnClickListener(v ->
                ActivityTransitions.finishWithTransition(Level7Activity.this, android.R.anim.fade_in, android.R.anim.fade_out));
    }

    private void loadPuzzle() {
        storyTextView.setText(currentPuzzle.storyRes);
        for (int i = 0; i < clueViews.length; i++) {
            clueViews[i].setText(currentPuzzle.clueResIds[i]);
        }
        hintTextView.setText("");
        hintsShown = 0;
    }

    private void setupSpinners() {
        List<String> items = new ArrayList<>();
        items.add(getString(R.string.select_item));
        for (int itemResId : currentPuzzle.itemResIds) {
            items.add(getString(itemResId));
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, items);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        for (Spinner spinner : personSpinners) {
            spinner.setAdapter(adapter);
        }
    }

    private void showHint() {
        if (isLevelWon) {
            return;
        }
        if (hintsShown < currentPuzzle.hintResIds.length) {
            hintTextView.setText(currentPuzzle.hintResIds[hintsShown]);
            hintsShown++;
        } else {
            Toast.makeText(this, R.string.toast_no_more_hints, Toast.LENGTH_SHORT).show();
        }
    }

    private void checkSolution() {
        if (isLevelWon) {
            return;
        }
        String selectItemStr = getString(R.string.select_item);
        String[] selections = new String[personSpinners.length];
        for (int i = 0; i < personSpinners.length; i++) {
            selections[i] = personSpinners[i].getSelectedItem().toString();
        }

        // Check if all items are selected
        for (String selection : selections) {
            if (selection.equals(selectItemStr)) {
                Toast.makeText(this, R.string.toast_assign_all, Toast.LENGTH_SHORT).show();
                return;
            }
        }

        // Check if items are unique
        for (int i = 0; i < selections.length; i++) {
            for (int j = i + 1; j < selections.length; j++) {
                if (selections[i].equals(selections[j])) {
                    Toast.makeText(this, R.string.toast_unique_items, Toast.LENGTH_SHORT).show();
                    return;
                }
            }
        }

        boolean isCorrect = true;
        for (int i = 0; i < personSpinners.length; i++) {
            if (!selections[i].equals(getString(currentPuzzle.solutionResIds[i]))) {
                isCorrect = false;
                break;
            }
        }

        if (isCorrect) {
            isLevelWon = true;
            playWinSound();
            vibrateSuccess();
            Toast.makeText(this, R.string.level_complete, Toast.LENGTH_LONG).show();
            saveStats();
            clearSavedState();
            handler.postDelayed(this::finish, 1000);
        } else {
            playFailSound();
            vibrateError();
            Toast.makeText(this, R.string.try_again, Toast.LENGTH_SHORT).show();
        }
    }

    private void saveStats() {
        saveLevelStats(7, startTime);
    }

    private void saveGameState() {
        SharedPreferences prefs = getSharedPreferences("TCPuzzleStats", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean("level_7_in_progress", true);
        // Persist elapsed play time so time spent outside the game never counts.
        editor.putLong("level_7_saved_elapsed_ms", Math.max(0L, System.currentTimeMillis() - startTime));

        // Save puzzle index and spinner selections
        int puzzleIndex = getPuzzleIndex(currentPuzzle);
        editor.putInt("level_7_saved_puzzle_index", puzzleIndex);

        for (int i = 0; i < personSpinners.length; i++) {
            editor.putInt("level_7_saved_spinner_" + i, personSpinners[i].getSelectedItemPosition());
        }

        editor.apply();
    }

    private void restoreState() {
        SharedPreferences prefs = getSharedPreferences("TCPuzzleStats", MODE_PRIVATE);
        if (!prefs.getBoolean("level_7_in_progress", false)) {
            return;
        }

        // Restore startTime from elapsed play time so time spent outside the
        // game never counts (legacy saves stored the absolute start time).
        long now = System.currentTimeMillis();
        if (prefs.contains("level_7_saved_elapsed_ms")) {
            startTime = now - prefs.getLong("level_7_saved_elapsed_ms", 0L);
        } else if (prefs.contains("level_7_saved_start_time")) {
            startTime = prefs.getLong("level_7_saved_start_time", now);
        } else {
            startTime = now;
        }

        // Restore puzzle
        int puzzleIndex = prefs.getInt("level_7_saved_puzzle_index", 0);
        currentPuzzle = LogicPuzzle.getPuzzle(puzzleIndex);
        loadPuzzle();
        setupSpinners();

        // Restore spinner selections
        for (int i = 0; i < personSpinners.length; i++) {
            int savedPosition = prefs.getInt("level_7_saved_spinner_" + i, 0);
            personSpinners[i].setSelection(savedPosition);
        }
    }

    private void clearSavedState() {
        SharedPreferences prefs = getSharedPreferences("TCPuzzleStats", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.remove("level_7_in_progress");
        editor.remove("level_7_saved_elapsed_ms");
        editor.remove("level_7_saved_start_time");
        editor.remove("level_7_saved_puzzle_index");
        for (int i = 0; i < 4; i++) {
            editor.remove("level_7_saved_spinner_" + i);
        }
        editor.apply();
    }

    private int getPuzzleIndex(LogicPuzzle.Puzzle puzzle) {
        for (int i = 0; i < LogicPuzzle.getPuzzleCount(); i++) {
            if (LogicPuzzle.getPuzzle(i) == puzzle) {
                return i;
            }
        }
        return 0;
    }

    private void restartLevel() {
        // Reset puzzle and spinners
        handler.removeCallbacksAndMessages(null);
        isLevelWon = false;
        currentPuzzle = LogicPuzzle.randomPuzzle();
        loadPuzzle();
        setupSpinners();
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
