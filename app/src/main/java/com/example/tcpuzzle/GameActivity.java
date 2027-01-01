package com.example.tcpuzzle;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.SoundPool;
import android.os.Build;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

public abstract class GameActivity extends AppCompatActivity {

    private static final String SETTINGS_PREFS = "TCPuzzleSettings";
    private static final String STATS_PREFS = "TCPuzzleStats";

    private SoundPool soundPool;
    private int mergeSoundId = 0;
    private int winSoundId = 0;
    private int failSoundId = 0;
    private boolean soundEnabled;
    private boolean vibrationEnabled;
    private GameProgressStore progressStore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        progressStore = new GameProgressStore(this);
        loadSettings();

        if (soundEnabled) {
            soundPool = new SoundPool.Builder().setMaxStreams(3).build();
            mergeSoundId = soundPool.load(this, R.raw.merge_sound, 1);
            winSoundId = soundPool.load(this, R.raw.win_sound, 1);
            failSoundId = soundPool.load(this, R.raw.fail_sound, 1);
        }
    }

    protected void saveLevelStats(int level, long startTime) {
        long elapsedSeconds = (System.currentTimeMillis() - startTime) / 1000;
        if (progressStore != null) {
            progressStore.recordGameCompletion(level, (int) elapsedSeconds, System.currentTimeMillis());
        }
        // Legacy keys maintained for backward compatibility during transition
        SharedPreferences stats = getSharedPreferences(STATS_PREFS, MODE_PRIVATE);
        String levelKey = "level_" + level;
        SharedPreferences.Editor editor = stats.edit()
                .putBoolean(levelKey + "_completed", true);

        long fastestTime = stats.getLong(levelKey + "_fastest_time", -1);
        if (fastestTime == -1 || elapsedSeconds < fastestTime) {
            editor.putLong(levelKey + "_fastest_time", elapsedSeconds);
        }
        editor.apply();
    }

    private void loadSettings() {
        SharedPreferences settings = getSharedPreferences(SETTINGS_PREFS, MODE_PRIVATE);
        soundEnabled = settings.getBoolean("sound_enabled", true);
        vibrationEnabled = settings.getBoolean("vibration_enabled", true);
    }

    protected boolean isSoundEnabled() {
        return soundEnabled;
    }

    protected boolean isVibrationEnabled() {
        return vibrationEnabled;
    }

    protected void playSound(int soundId) {
        if (soundPool == null || soundId == 0) {
            return;
        }
        soundPool.play(soundId, 1f, 1f, 0, 0, 1f);
    }

    protected void playMergeSound() {
        playSound(mergeSoundId);
    }

    protected void playWinSound() {
        playSound(winSoundId);
    }

    protected void playFailSound() {
        playSound(failSoundId);
    }

    protected void vibrate(long milliseconds) {
        if (!vibrationEnabled) {
            return;
        }
        Vibrator vibrator = getVibrator();
        if (vibrator != null && vibrator.hasVibrator()) {
            vibrator.vibrate(VibrationEffect.createOneShot(milliseconds, VibrationEffect.DEFAULT_AMPLITUDE));
        }
    }

    @SuppressWarnings("deprecation")
    private Vibrator getVibrator() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            VibratorManager manager = (VibratorManager) getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
            return manager != null ? manager.getDefaultVibrator() : null;
        }
        return (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
    }

    protected void vibrateSuccess() {
        vibrate(30);
    }

    protected void vibrateError() {
        vibrate(50);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (soundPool != null) {
            soundPool.release();
            soundPool = null;
        }
    }
}
