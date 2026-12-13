package com.example.tcpuzzle;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.IntStream;

public class Level1Activity extends GameActivity {

    private GridLayout ingredientsGrid;
    private TextView statusText;
    private TextView taskDescription;
    private TextView beakerContents;
    private TextView beakerCount;

    private final List<String> availableIngredients = new ArrayList<>();
    private final List<String> beakerContentsList = new ArrayList<>();

    private RecipeBook recipeBook = new RecipeBook();
    private Recipe currentRecipe;
    private int completedRecipes = 0;
    private int recipesToComplete;

    private long startTime;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean isTransitioning = false;
    private boolean isLevelCompleted = false;

    private static final int MAX_BEAKER_SIZE = MergeLogic.MAX_BEAKER_SIZE;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        androidx.activity.EdgeToEdge.enable(this);
        setContentView(R.layout.activity_level1);
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.level1), (v, insets) -> {
            androidx.core.graphics.Insets systemBars = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ingredientsGrid = findViewById(R.id.ingredientsGrid);
        statusText = findViewById(R.id.statusText);
        taskDescription = findViewById(R.id.taskDescription);
        beakerContents = findViewById(R.id.beakerContents);
        beakerCount = findViewById(R.id.beakerCount);
        Button mergeButton = findViewById(R.id.mergeButton);
        Button clearButton = findViewById(R.id.clearButton);
        Button restartButton = findViewById(R.id.restartButton);
        Button backButton = findViewById(R.id.backButton);

        mergeButton.setOnClickListener(v -> handleMix());
        clearButton.setOnClickListener(v -> handleClear());
        restartButton.setOnClickListener(v -> restartLevel());
        backButton.setOnClickListener(v -> {
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        // Difficulty: 0 = Easy (3 recipes), 1 = Normal (5 recipes), 2 = Hard (7 recipes)
        SharedPreferences settings = getSharedPreferences("TCPuzzleSettings", MODE_PRIVATE);
        int difficulty = settings.getInt("difficulty", 1);
        if (difficulty == 0) {
            recipesToComplete = 3;
        } else if (difficulty == 2) {
            recipesToComplete = 7;
        } else {
            recipesToComplete = 5;
        }

        if (getSharedPreferences("TCPuzzleStats", MODE_PRIVATE).getBoolean("level_1_in_progress", false)) {
            restoreState();
        } else {
            startTime = System.currentTimeMillis();
            loadNewRecipe();
        }
        if (currentRecipe == null) {
            startTime = System.currentTimeMillis();
            loadNewRecipe();
        } else {
            populateAvailableIngredients();
        }
        markInProgress();
        updateIngredientsGrid();
        updateBeakerDisplay();
        updateStatus();
    }

    private void loadNewRecipe() {
        currentRecipe = recipeBook.getRandomRecipe();
        populateAvailableIngredients();
        beakerContentsList.clear();
    }

    private void populateAvailableIngredients() {
        availableIngredients.clear();
        for (String ingredient : currentRecipe.getIngredients()) {
            if (!availableIngredients.contains(ingredient)) {
                availableIngredients.add(ingredient);
            }
        }

        String[] possibleExtras = {"Milk", "Coffee", "Tea", "Sugar", "Cocoa", "Water", "Ice", "Spice"};
        while (availableIngredients.size() < 4) {
            String randomExtra = possibleExtras[(int) (Math.random() * possibleExtras.length)];
            if (!availableIngredients.contains(randomExtra)) {
                availableIngredients.add(randomExtra);
            }
        }
        Collections.shuffle(availableIngredients);
    }

    private void updateIngredientsGrid() {
        ingredientsGrid.removeAllViews();
        ingredientsGrid.setRowCount(1);
        ingredientsGrid.setColumnCount(availableIngredients.size());
        IntStream.range(0, availableIngredients.size()).forEach(i -> {
            String ingredient = availableIngredients.get(i);
            Button btn = new Button(this);
            btn.setText(ingredient);
            btn.setTextSize(16);
            btn.setTypeface(btn.getTypeface(), android.graphics.Typeface.BOLD);

            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.setMargins(12, 6, 12, 6);
            btn.setLayoutParams(params);

            btn.setBackgroundResource(R.drawable.nature_button_chip_bg);
            btn.setTextColor(getResources().getColor(android.R.color.white, getTheme()));
            btn.setPadding(40, 20, 40, 20);
            btn.setOnClickListener(v -> handleIngredientClick(i));
            ingredientsGrid.addView(btn);
        });
    }

    private void handleIngredientClick(int index) {
        if (isTransitioning || isLevelCompleted) {
            return;
        }
        String ingredient = availableIngredients.get(index);

        if (beakerContentsList.size() >= MAX_BEAKER_SIZE) {
            Toast.makeText(this, "Beaker is full! Max 4 items.", Toast.LENGTH_SHORT).show();
            return;
        }

        beakerContentsList.add(ingredient);
        updateBeakerDisplay();

        Toast.makeText(this, "Added " + ingredient + " to beaker", Toast.LENGTH_SHORT).show();
    }

    private void handleMix() {
        if (isTransitioning || isLevelCompleted) {
            return;
        }
        if (beakerContentsList.isEmpty()) {
            playFailSound();
            vibrateError();
            Toast.makeText(this, "Beaker is empty! Add ingredients first.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (beakerContentsList.size() < 2) {
            Toast.makeText(this, "Need at least 2 ingredients to mix!", Toast.LENGTH_SHORT).show();
            return;
        }

        String result = MergeLogic.attemptMerge(beakerContentsList, currentRecipe);
        if (result == null) {
            playFailSound();
            vibrateError();
            Toast.makeText(this, "These ingredients don't combine well!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (result.equals(currentRecipe.getResult())) {
            // The recipe was completed.
            beakerContentsList.clear();
            beakerContentsList.add(result);
            updateBeakerDisplay();
            playWinSound();
            vibrateSuccess();

            Toast.makeText(this, "Mixed into: " + result, Toast.LENGTH_SHORT).show();
            checkRecipeCompletion(result);
        } else {
            // Intermediate step, e.g. Coffee Milk for the Latte.
            beakerContentsList.clear();
            beakerContentsList.add(result);
            updateBeakerDisplay();
            playMergeSound();
            vibrateSuccess();
            Toast.makeText(this, "Created " + result + "! Keep going.", Toast.LENGTH_SHORT).show();
        }
    }

    private void handleClear() {
        if (isTransitioning || isLevelCompleted) {
            return;
        }
        beakerContentsList.clear();
        updateBeakerDisplay();
        Toast.makeText(this, "Beaker cleared", Toast.LENGTH_SHORT).show();
    }

    private void updateBeakerDisplay() {
        if (beakerContentsList.isEmpty()) {
            beakerContents.setText(R.string.empty);
            beakerCount.setText(getString(R.string.beaker_count, 0, MAX_BEAKER_SIZE));
        } else {
            StringBuilder contentsText = new StringBuilder();
            IntStream.range(0, beakerContentsList.size()).forEach(i -> {
                if (i > 0) {
                    contentsText.append(" + ");
                }
                contentsText.append(beakerContentsList.get(i));
            });
            beakerContents.setText(contentsText.toString());
            beakerCount.setText(getString(R.string.beaker_count, beakerContentsList.size(), MAX_BEAKER_SIZE));
        }

        LinearLayout beakerContainer = findViewById(R.id.beakerContainer);
        if (beakerContentsList.size() >= MAX_BEAKER_SIZE) {
            beakerContainer.setBackgroundResource(R.drawable.wood_panel_bg);
            beakerContainer.setAlpha(0.7f); // Dim it a bit when full
        } else {
            beakerContainer.setBackgroundResource(R.drawable.wood_panel_bg);
            beakerContainer.setAlpha(1.0f);
        }
    }

    private void checkRecipeCompletion(String result) {
        if (result.equals(currentRecipe.getResult())) {
            isTransitioning = true;
            completedRecipes++;
            Toast.makeText(this, "Recipe " + completedRecipes + "/" + recipesToComplete + " Complete!", Toast.LENGTH_SHORT).show();

            handler.postDelayed(() -> {
                if (completedRecipes >= recipesToComplete) {
                    isLevelCompleted = true;
                    statusText.setText(R.string.level_complete);
                    Toast.makeText(this, getString(R.string.level_complete) + " You made " + recipesToComplete + " recipes!", Toast.LENGTH_LONG).show();
                    saveStats();
                    clearSavedState();
                    handler.postDelayed(this::finish, 1000);
                } else {
                    loadNewRecipe();
                    updateIngredientsGrid();
                    updateBeakerDisplay();
                    updateStatus();
                    isTransitioning = false;
                    markInProgress();
                }
            }, 1500);
        }
    }

    private void updateStatus() {
        if (completedRecipes < recipesToComplete) {
            statusText.setText(getString(R.string.recipe_progress, (completedRecipes + 1), recipesToComplete, currentRecipe.getResult()));
            taskDescription.setText(getString(R.string.ingredients_needed, currentRecipe.getDescription()));
        }
    }

    private void saveStats() {
        long endTime = System.currentTimeMillis();
        long timeTakenSeconds = (endTime - startTime) / 1000;

        SharedPreferences sharedPreferences = getSharedPreferences("TCPuzzleStats", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();

        String levelKey = "level_1";
        editor.putBoolean(levelKey + "_completed", true);

        long fastestTime = sharedPreferences.getLong(levelKey + "_fastest_time", -1);
        if (fastestTime == -1 || timeTakenSeconds < fastestTime) {
            editor.putLong(levelKey + "_fastest_time", timeTakenSeconds);
        }

        editor.apply();

        // Bug 6: Show unlock toast for next level
        Toast.makeText(this, getString(R.string.level_unlock_toast, 1, 2), Toast.LENGTH_SHORT).show();
    }

    // --- Mid-game save / restore ---

    private void saveGameState() {
        markInProgress();
    }

    private void restoreState() {
        SharedPreferences prefs = getSharedPreferences("TCPuzzleStats", MODE_PRIVATE);
        if (!prefs.getBoolean("level_1_in_progress", false)) {
            return;
        }
        String result = prefs.getString("level_1_saved_result", null);
        String ingredients = prefs.getString("level_1_saved_ingredients", null);
        String description = prefs.getString("level_1_saved_description", null);
        String savedBeaker = prefs.getString("level_1_saved_beaker", "");
        // Bug 3: Restore startTime
        startTime = prefs.getLong("level_1_saved_start_time", System.currentTimeMillis());
        if (result == null || ingredients == null) {
            clearSavedState();
            return;
        }
        currentRecipe = new Recipe(result, Arrays.asList(ingredients.split(",", -1)).toArray(new String[0]), description);
        beakerContentsList.clear();
        if (savedBeaker != null && !savedBeaker.isEmpty()) {
            beakerContentsList.addAll(Arrays.asList(savedBeaker.split(",", -1)));
        }
        // Restore completedRecipes count
        completedRecipes = prefs.getInt("level_1_completed_count", 0);
    }

    private void markInProgress() {
        if (currentRecipe == null) {
            return;
        }
        SharedPreferences prefs = getSharedPreferences("TCPuzzleStats", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean("level_1_in_progress", true);
        editor.putLong("level_1_saved_start_time", startTime); // Bug 3: save startTime
        editor.putString("level_1_saved_beaker", String.join(",", beakerContentsList));
        editor.putString("level_1_saved_result", currentRecipe.getResult());
        editor.putString("level_1_saved_ingredients", String.join(",", currentRecipe.getIngredients()));
        editor.putString("level_1_saved_description", currentRecipe.getDescription());
        editor.putInt("level_1_completed_count", completedRecipes); // Bug 3: save completed count
        editor.apply();
    }

    private void clearSavedState() {
        SharedPreferences prefs = getSharedPreferences("TCPuzzleStats", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.remove("level_1_in_progress");
        editor.remove("level_1_saved_start_time"); // Bug 3: clear saved startTime
        editor.remove("level_1_saved_beaker");
        editor.remove("level_1_saved_result");
        editor.remove("level_1_saved_ingredients");
        editor.remove("level_1_saved_description");
        editor.remove("level_1_completed_count"); // Bug 3: clear completed count
        editor.apply();
    }

    private void restartLevel() {
        handler.removeCallbacksAndMessages(null);
        isTransitioning = false;
        isLevelCompleted = false;
        startTime = System.currentTimeMillis();
        completedRecipes = 0;
        beakerContentsList.clear();
        loadNewRecipe();
        updateIngredientsGrid();
        updateBeakerDisplay();
        updateStatus();
        markInProgress();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (!isLevelCompleted) {
            saveGameState();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }
}
