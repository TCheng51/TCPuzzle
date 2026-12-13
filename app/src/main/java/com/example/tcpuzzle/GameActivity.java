package com.example.tcpuzzle;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.SoundPool;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public abstract class GameActivity extends AppCompatActivity {

    private static final String SETTINGS_PREFS = "TCPuzzleSettings";

    private SoundPool soundPool;
    private int mergeSoundId = 0;
    private int winSoundId = 0;
    private int failSoundId = 0;
    private boolean soundEnabled;
    private boolean vibrationEnabled;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_game);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.game), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        loadSettings();

        if (soundEnabled) {
            soundPool = new SoundPool.Builder().setMaxStreams(3).build();
            mergeSoundId = soundPool.load(this, R.raw.merge_sound, 1);
            winSoundId = soundPool.load(this, R.raw.win_sound, 1);
            failSoundId = soundPool.load(this, R.raw.fail_sound, 1);
        }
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
        Vibrator vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        if (vibrator != null && vibrator.hasVibrator()) {
            vibrator.vibrate(VibrationEffect.createOneShot(milliseconds, VibrationEffect.DEFAULT_AMPLITUDE));
        }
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
