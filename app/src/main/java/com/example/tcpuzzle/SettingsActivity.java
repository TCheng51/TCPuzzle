package com.example.tcpuzzle;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.os.LocaleListCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class SettingsActivity extends AppCompatActivity {

    private static final String SETTINGS_PREFS = "TCPuzzleSettings";
    private static final String KEY_SOUND = "sound_enabled";
    private static final String KEY_VIBRATION = "vibration_enabled";
    private static final String KEY_THEME_NIGHT = "theme_night";
    private static final String KEY_LANGUAGE_TAG = "language_tag";

    private static final String LANG_SYSTEM = "";
    private static final String LANG_EN = "en";
    private static final String LANG_ZH_CN = "zh-CN";
    private static final String LANG_ZH_TW = "zh-TW";

    private SharedPreferences settings;
    private Button langSystemButton;
    private Button langEnglishButton;
    private Button langZhCnButton;
    private Button langZhTwButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_settings);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.settings), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        settings = getSharedPreferences(SETTINGS_PREFS, MODE_PRIVATE);

        SwitchCompat soundSwitch = findViewById(R.id.soundSwitch);
        SwitchCompat vibrationSwitch = findViewById(R.id.vibrationSwitch);
        SwitchCompat themeSwitch = findViewById(R.id.themeSwitch);
        Button backButton = findViewById(R.id.backButton);

        langSystemButton = findViewById(R.id.langSystemButton);
        langEnglishButton = findViewById(R.id.langEnglishButton);
        langZhCnButton = findViewById(R.id.langZhCnButton);
        langZhTwButton = findViewById(R.id.langZhTwButton);

        soundSwitch.setChecked(settings.getBoolean(KEY_SOUND, true));
        vibrationSwitch.setChecked(settings.getBoolean(KEY_VIBRATION, true));
        themeSwitch.setChecked(settings.getBoolean(KEY_THEME_NIGHT, false));

        // Allow tapping anywhere on a setting row to toggle its switch.
        findViewById(R.id.soundRow).setOnClickListener(v -> soundSwitch.toggle());
        findViewById(R.id.vibrationRow).setOnClickListener(v -> vibrationSwitch.toggle());
        findViewById(R.id.themeRow).setOnClickListener(v -> themeSwitch.toggle());

        soundSwitch.setOnCheckedChangeListener((buttonView, isChecked) ->
                settings.edit().putBoolean(KEY_SOUND, isChecked).apply());

        vibrationSwitch.setOnCheckedChangeListener((buttonView, isChecked) ->
                settings.edit().putBoolean(KEY_VIBRATION, isChecked).apply());

        themeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            settings.edit().putBoolean(KEY_THEME_NIGHT, isChecked).apply();
            int mode = isChecked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO;
            AppCompatDelegate.setDefaultNightMode(mode);
            recreate();
        });

        langSystemButton.setOnClickListener(v -> applyLanguage(LANG_SYSTEM));
        langEnglishButton.setOnClickListener(v -> applyLanguage(LANG_EN));
        langZhCnButton.setOnClickListener(v -> applyLanguage(LANG_ZH_CN));
        langZhTwButton.setOnClickListener(v -> applyLanguage(LANG_ZH_TW));

        updateLanguageSelectionUI(getCurrentLanguageTag());

        backButton.setOnClickListener(v ->
                ActivityTransitions.finishWithTransition(SettingsActivity.this, android.R.anim.fade_in, android.R.anim.fade_out));
    }

    private void applyLanguage(String languageTag) {
        String current = getCurrentLanguageTag();
        if (current.equals(languageTag)) {
            return;
        }
        settings.edit().putString(KEY_LANGUAGE_TAG, languageTag).apply();
        updateLanguageSelectionUI(languageTag);

        LocaleListCompat locales = languageTag.isEmpty()
                ? LocaleListCompat.getEmptyLocaleList()
                : LocaleListCompat.forLanguageTags(languageTag);
        AppCompatDelegate.setApplicationLocales(locales);
    }

    private String getCurrentLanguageTag() {
        LocaleListCompat appLocales = AppCompatDelegate.getApplicationLocales();
        if (appLocales.isEmpty()) {
            return LANG_SYSTEM;
        }
        String tag = appLocales.toLanguageTags();
        if (tag.startsWith("zh-TW") || tag.startsWith("zh-Hant") || tag.startsWith("zh-HK")) {
            return LANG_ZH_TW;
        }
        if (tag.startsWith("zh")) {
            return LANG_ZH_CN;
        }
        if (tag.startsWith("en")) {
            return LANG_EN;
        }
        return LANG_SYSTEM;
    }

    private void updateLanguageSelectionUI(String selectedTag) {
        styleLanguageButton(langSystemButton, LANG_SYSTEM.equals(selectedTag));
        styleLanguageButton(langEnglishButton, LANG_EN.equals(selectedTag));
        styleLanguageButton(langZhCnButton, LANG_ZH_CN.equals(selectedTag));
        styleLanguageButton(langZhTwButton, LANG_ZH_TW.equals(selectedTag));
    }

    private void styleLanguageButton(Button button, boolean selected) {
        if (selected) {
            button.setBackgroundResource(R.drawable.settings_lang_selected_bg);
            button.setTextColor(ContextCompat.getColor(this, R.color.white));
        } else {
            button.setBackgroundResource(R.drawable.settings_lang_unselected_bg);
            button.setTextColor(ContextCompat.getColor(this, R.color.nature_text_dark));
        }
    }
}
