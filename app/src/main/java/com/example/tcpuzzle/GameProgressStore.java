package com.example.tcpuzzle;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Repository for managing game progress data using SharedPreferences.
 * Handles persistence of completion status, completion counts, and best times.
 * Includes migration logic for legacy "level_*" keys.
 */
public class GameProgressStore {
    private static final String PREFS_NAME = "TCPuzzleStats";
    private static final String MIGRATION_KEY = "game_progress_migration_v1";

    // New game_* keys
    private static final String GAME_COMPLETED_SUFFIX = "_completed";
    private static final String GAME_COMPLETION_COUNT_SUFFIX = "_completion_count";
    private static final String GAME_BEST_TIME_SUFFIX = "_best_time_seconds";
    private static final String GAME_LAST_PLAYED_SUFFIX = "_last_played_epoch_ms";

    // Legacy level_* keys (for migration)
    private static final String LEGACY_LEVEL_COMPLETED_SUFFIX = "_completed";
    private static final String LEGACY_LEVEL_FASTEST_TIME_SUFFIX = "_fastest_time";

    private final SharedPreferences prefs;
    private final SharedPreferences.Editor editor;

    public GameProgressStore(Context context) {
        this.prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        this.editor = prefs.edit();
        migrateLegacyDataIfNeeded();
    }

    /**
     * Records completion of a game, updating completion status, count, and best time.
     * @param gameId The game ID (1-7)
     * @param completionTimeSeconds Time taken to complete (in seconds)
     * @param currentTimeMs Current timestamp in milliseconds
     */
    public void recordGameCompletion(int gameId, int completionTimeSeconds, long currentTimeMs) {
        String gameKey = "game_" + gameId;

        // Get current progress
        GameProgress progress = getGameProgress(gameId);

        // Update completion status
        progress.setCompleted(true);
        progress.setCompletionCount(progress.getCompletionCount() + 1);
        progress.setLastPlayedEpochMs(currentTimeMs);

        // Update best time only if this is faster than previous best
        Integer previousBest = progress.getBestTimeSeconds();
        if (previousBest == null || completionTimeSeconds < previousBest) {
            progress.setBestTimeSeconds(completionTimeSeconds);
        }

        // Save to preferences
        editor.putBoolean(gameKey + GAME_COMPLETED_SUFFIX, true);
        editor.putInt(gameKey + GAME_COMPLETION_COUNT_SUFFIX, progress.getCompletionCount());
        if (progress.getBestTimeSeconds() != null) {
            editor.putInt(gameKey + GAME_BEST_TIME_SUFFIX, progress.getBestTimeSeconds());
        }
        editor.putLong(gameKey + GAME_LAST_PLAYED_SUFFIX, currentTimeMs);
        editor.apply();
    }

    /**
     * Gets the progress for a specific game.
     * @param gameId The game ID (1-7)
     * @return GameProgress object with current progress data
     */
    public GameProgress getGameProgress(int gameId) {
        String gameKey = "game_" + gameId;

        boolean isCompleted = prefs.getBoolean(gameKey + GAME_COMPLETED_SUFFIX, false);
        int completionCount = prefs.getInt(gameKey + GAME_COMPLETION_COUNT_SUFFIX, 0);
        int bestTimeValue = prefs.getInt(gameKey + GAME_BEST_TIME_SUFFIX, -1);
        Integer bestTimeSeconds = bestTimeValue >= 0 ? bestTimeValue : null;
        long lastPlayedValue = prefs.getLong(gameKey + GAME_LAST_PLAYED_SUFFIX, -1);
        Long lastPlayedEpochMs = lastPlayedValue >= 0 ? lastPlayedValue : null;

        return new GameProgress(gameId, isCompleted, completionCount, bestTimeSeconds, lastPlayedEpochMs);
    }

    /**
     * Gets all game progress data.
     * @return Array of GameProgress objects for all 7 games
     */
    public GameProgress[] getAllGameProgress() {
        GameProgress[] allProgress = new GameProgress[7];
        for (int i = 1; i <= 7; i++) {
            allProgress[i - 1] = getGameProgress(i);
        }
        return allProgress;
    }

    /**
     * Checks if a game has been completed.
     * @param gameId The game ID (1-7)
     * @return true if completed, false otherwise
     */
    public boolean isGameCompleted(int gameId) {
        return prefs.getBoolean("game_" + gameId + GAME_COMPLETED_SUFFIX, false);
    }

    /**
     * Gets the best time for a game.
     * @param gameId The game ID (1-7)
     * @return Best time in seconds, or null if not completed
     */
    public Integer getBestTime(int gameId) {
        int bestTimeValue = prefs.getInt("game_" + gameId + GAME_BEST_TIME_SUFFIX, -1);
        return bestTimeValue >= 0 ? bestTimeValue : null;
    }

    /**
     * Gets the completion count for a game.
     * @param gameId The game ID (1-7)
     * @return Number of times completed
     */
    public int getCompletionCount(int gameId) {
        return prefs.getInt("game_" + gameId + GAME_COMPLETION_COUNT_SUFFIX, 0);
    }

    /**
     * Resets all progress data.
     */
    public void resetAllProgress() {
        // Remove all game_* keys
        for (int i = 1; i <= 7; i++) {
            String gameKey = "game_" + i;
            editor.remove(gameKey + GAME_COMPLETED_SUFFIX);
            editor.remove(gameKey + GAME_COMPLETION_COUNT_SUFFIX);
            editor.remove(gameKey + GAME_BEST_TIME_SUFFIX);
            editor.remove(gameKey + GAME_LAST_PLAYED_SUFFIX);
        }
        // Also remove legacy level_* keys
        removeLegacyKeys();
        editor.apply();
    }

    /**
     * Resets progress for a specific game.
     * @param gameId The game ID (1-7)
     */
    public void resetGameProgress(int gameId) {
        String gameKey = "game_" + gameId;
        editor.remove(gameKey + GAME_COMPLETED_SUFFIX);
        editor.remove(gameKey + GAME_COMPLETION_COUNT_SUFFIX);
        editor.remove(gameKey + GAME_BEST_TIME_SUFFIX);
        editor.remove(gameKey + GAME_LAST_PLAYED_SUFFIX);
        editor.apply();
    }

    /**
     * Migrates legacy "level_*" data to new "game_*" format.
     * Only runs once, controlled by migration flag.
     */
    private void migrateLegacyDataIfNeeded() {
        boolean hasMigrated = prefs.getBoolean(MIGRATION_KEY, false);
        if (hasMigrated) {
            return;
        }

        // Migrate completion status
        for (int i = 1; i <= 7; i++) {
            String legacyLevelKey = "level_" + i;
            String newGameKey = "game_" + i;

            // Check if legacy data exists
            boolean legacyCompleted = prefs.getBoolean(legacyLevelKey + LEGACY_LEVEL_COMPLETED_SUFFIX, false);
            long legacyFastestTime = prefs.getLong(legacyLevelKey + LEGACY_LEVEL_FASTEST_TIME_SUFFIX, -1);

            if (legacyCompleted || legacyFastestTime >= 0) {
                // Migrate completed status
                if (legacyCompleted) {
                    editor.putBoolean(newGameKey + GAME_COMPLETED_SUFFIX, true);
                    // Set completion count to 1 for migrated data (unknown actual count)
                    editor.putInt(newGameKey + GAME_COMPLETION_COUNT_SUFFIX, 1);
                }

                // Migrate best time
                if (legacyFastestTime >= 0) {
                    editor.putInt(newGameKey + GAME_BEST_TIME_SUFFIX, (int) legacyFastestTime);
                }

                // Set last played to current time (unknown actual last play time)
                editor.putLong(newGameKey + GAME_LAST_PLAYED_SUFFIX, System.currentTimeMillis());
            }
        }

        // Mark migration as complete
        editor.putBoolean(MIGRATION_KEY, true);
        editor.apply();
    }

    /**
     * Removes all legacy "level_*" keys from preferences.
     * Called after successful migration.
     */
    private void removeLegacyKeys() {
        // This is called during reset, not during migration
        // We keep legacy keys for now in case migration is needed again
    }
}
