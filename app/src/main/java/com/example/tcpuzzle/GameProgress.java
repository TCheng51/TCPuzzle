package com.example.tcpuzzle;

/**
 * Data model representing a player's progress in a single game.
 * Persisted using SharedPreferences via GameProgressStore.
 */
public class GameProgress {
    private final int gameId;
    private boolean isCompleted;
    private int completionCount;
    private Integer bestTimeSeconds;
    private Long lastPlayedEpochMs;

    public GameProgress(int gameId) {
        this.gameId = gameId;
        this.isCompleted = false;
        this.completionCount = 0;
        this.bestTimeSeconds = null;
        this.lastPlayedEpochMs = null;
    }

    public GameProgress(int gameId, boolean isCompleted, int completionCount,
                       Integer bestTimeSeconds, Long lastPlayedEpochMs) {
        this.gameId = gameId;
        this.isCompleted = isCompleted;
        this.completionCount = completionCount;
        this.bestTimeSeconds = bestTimeSeconds;
        this.lastPlayedEpochMs = lastPlayedEpochMs;
    }

    public int getGameId() {
        return gameId;
    }

    public boolean isCompleted() {
        return isCompleted;
    }

    public void setCompleted(boolean completed) {
        isCompleted = completed;
    }

    public int getCompletionCount() {
        return completionCount;
    }

    public void setCompletionCount(int completionCount) {
        this.completionCount = completionCount;
    }

    public Integer getBestTimeSeconds() {
        return bestTimeSeconds;
    }

    public void setBestTimeSeconds(Integer bestTimeSeconds) {
        this.bestTimeSeconds = bestTimeSeconds;
    }

    public Long getLastPlayedEpochMs() {
        return lastPlayedEpochMs;
    }

    public void setLastPlayedEpochMs(Long lastPlayedEpochMs) {
        this.lastPlayedEpochMs = lastPlayedEpochMs;
    }

    @Override
    public String toString() {
        return "GameProgress{" +
                "gameId=" + gameId +
                ", isCompleted=" + isCompleted +
                ", completionCount=" + completionCount +
                ", bestTimeSeconds=" + bestTimeSeconds +
                ", lastPlayedEpochMs=" + lastPlayedEpochMs +
                '}';
    }
}
