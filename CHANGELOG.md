# Changelog

All notable changes to the **TCPuzzle** project will be documented in this file.

## [1.4.2] - 2027-01-02

### Fixed

- **Game 4 Showed Game 2's Instructions**: The Number Puzzle screen displayed the Mini Merge instructions (`level2_instructions`) under the id `level2Instructions`. It now shows the correct Game 4 instructions (`level4_instructions`) with a properly named `level4Instructions` id.
- **Game 4 Crash When Restoring a Corrupt Save**: `Level4Activity.restoreState()` parsed the saved board without any validation, so a truncated or malformed save threw an exception during `onCreate()`. Restored boards are now length-checked, parsed inside a `try/catch`, and validated as a solvable 3x3 configuration (tiles 0–8, exactly one blank, consistent empty position, even inversion count); invalid saves fall back to a fresh shuffled board, matching Games 3 and 5.
- **Dark Theme Lost After App Restart**: The dark theme only lived for the current process — `AppCompatDelegate.setDefaultNightMode()` was called solely from SettingsActivity, so the app reverted to the system theme on every restart even though the switch still showed dark as enabled. A new `TcpuzzleApp` application class now re-applies the saved `theme_night` preference at process startup (registered via `android:name` in the manifest).
- **Dark Theme Visually Ineffective**: Night mode previously looked almost identical to light mode because the main surfaces were light-colored shape drawables with hardcoded colors. Added `drawable-night/` variants of `nature_background`, `wood_panel_bg`, `bordered_panel`, and `settings_lang_unselected_bg`, plus a `values-night/colors.xml` palette that flips text colors (`nature_text_dark`, `nature_text_medium`, `nature_green_dark`, `nature_green_primary`, `nature_brown_dark`, `nature_brown_primary`, `nature_bg_light`) so text stays readable on the dark surfaces. The statistics table header and Level 1 maze walls/path keep their contrast via a new stable `nature_green_deep` color and night overrides.
- **Game 7 Spinners Were Unlabeled**: The four logic-grid spinners (Amy, Ben, Cody, Dana) had no visible labels, leaving users to guess which dropdown belonged to whom. Each spinner now has a bold label above it using the existing `amy`/`ben`/`cody`/`dana` strings (already translated in all three locales — no new strings added).
- **Inconsistent Timer Semantics Across Games**: Games 2, 4, and 7 saved the absolute start time, so time spent outside the app counted toward the timer and best time, while Games 1, 3, 5, and 6 already restored elapsed time. All games now use one rule — **time away from the app never counts**: `GameActivity` records when a game is backgrounded and a new `excludeBackgroundTime()` helper re-anchors each game's start time in `onResume()`. Games 2, 4, and 7 now persist `elapsed_ms` instead of an absolute start time (with legacy-key fallback), and Game 1 passes its manual-pause state so the pause logic doesn't double-count.

### Technical Details

- **Modified Files**:
  - `activity_level4.xml` — Renamed `level2Instructions` → `level4Instructions`, pointed text at `@string/level4_instructions`
  - `Level4Activity.java` — Added save validation (`parseSavedBoard`, `hasValidTileSet`, `hasEvenInversions`), elapsed-based save/restore with legacy fallback, `onResume()` background-time re-anchor
  - `GameActivity.java` — Added `backgroundedAtMs` tracking in `onPause()` and `excludeBackgroundTime(startTime, clockPaused)` helper
  - `Level1Activity.java`–`Level7Activity.java` — `onResume()` re-anchors `startTime`; Games 2 and 7 persist `level_N_saved_elapsed_ms` (legacy `level_N_saved_start_time` still read and cleared)
  - `activity_level7.xml` — Added four spinner labels
  - `AndroidManifest.xml`, `TcpuzzleApp.java` (new) — Re-apply saved night mode at process startup
  - `values-night/themes.xml` — Added `colorOnPrimary` so default-colored surfaces keep dark text in night mode
  - `values-night/colors.xml` (new), `values/colors.xml` — Night text/surface palette; new `nature_green_deep`
  - `drawable-night/` (new) — Night variants of `nature_background`, `wood_panel_bg`, `bordered_panel`, `settings_lang_unselected_bg`
  - `activity_statistics.xml` — Header row uses non-flipping `nature_green_deep`
  - `app/build.gradle.kts` — `versionName` 1.4.2, `versionCode` 2
- **Backward Compatibility**: Legacy absolute-start-time save keys are read once and migrated to elapsed-time keys; corrupt Game 4 saves degrade to a fresh board instead of crashing.

---

## [1.4.1] - 2027-01-01

### Fixed

- **Statistics Screen String Errors**: Fixed missing and incorrect string resources in Chinese (Simplified and Traditional) locales. Added all missing `level_X_full_name`, `level_X_title`, and `level_X` strings. Corrected swapped game names (Sudoku was incorrectly labeled as Game 7 instead of Game 5, and Logic Grid was incorrectly labeled as Game 5 instead of Game 7).
- **StatisticsActivity Data Source**: Updated `StatisticsActivity` to use `GameProgressStore` instead of reading legacy `level_*` SharedPreferences keys directly. Now displays completion status and best times from the same data source as the Game Selection screen.
- **Time Format Consistency**: Changed statistics time display from plurals (`"%d seconds"`) to `MM:SS` format (e.g., "01:23"), consistent with the Game Selection screen.
- **Level1Activity Save State**: Fixed game state saving in `Level1Activity.onPause()` — now saves whenever the level isn't won, not just when paused. Progress is preserved even if the user backgrounds the app without pausing.
- **Level7Activity Hardcoded Puzzle Count**: Replaced hardcoded puzzle count (`2`) with `LogicPuzzle.getPuzzleCount()` to support adding more puzzles in the future.
- **Hardcoded Toast Strings**: Replaced all hardcoded English Toast messages in `Level2Activity` and `Level7Activity` with string resources, enabling proper localization.
- **LogicPuzzle Hint Strings**: Converted hardcoded hint strings to string resources (`int[] hintResIds` instead of `String[] hints`), enabling multi-language support for hints.
- **GameActivity Legacy Key Writing**: Removed dual-writing to legacy `level_*` keys in `GameActivity.saveLevelStats()`. Now only writes to `GameProgressStore` (new `game_*` keys). Migration handles legacy data conversion.

### Added

- **New String Resources**: Added 10 hint strings and 13 Toast message strings to all three languages (English, Simplified Chinese, Traditional Chinese).
- **LogicPuzzle.getPuzzleCount()**: New method to retrieve the total number of available logic puzzles.

### Technical Details

- **Modified Files**:
  - `StatisticsActivity.java` — Switched to `GameProgressStore`, updated time format, improved back button transition
  - `Level1Activity.java` — Fixed `onPause()` save condition
  - `Level7Activity.java` — Fixed hardcoded puzzle count, replaced Toast strings with resources, updated to use `hintResIds`
  - `Level2Activity.java` — Replaced 10 hardcoded Toast strings with resources
  - `LogicPuzzle.java` — Changed hints to string resource IDs, added `getPuzzleCount()`
  - `GameActivity.java` — Removed legacy key dual-writing, removed unused `STATS_PREFS` constant
  - `strings.xml` (English, zh-rCN, zh-rTW) — Added missing level strings, fixed swapped game names, added hint and Toast strings
- **Backward Compatibility**: Legacy `level_*` keys are still migrated by `GameProgressStore` on first launch. No user action required.

---

## [1.4.0] - 2027-01-01

### Changed

- **Level → Game Terminology**: Refactored all "Level" references to "Game" throughout the app, including UI labels, titles, and user-facing strings. Games are now labeled "Game 1" through "Game 7" instead of "Level 1" through "Level 7".
- **Game Order Updated**: Reordered games to match recommended progression:
  - Game 1: Mini Maze (was Level 3)
  - Game 2: Mini Merge (was Level 1)
  - Game 3: Circuit Connect (was Level 5)
  - Game 4: Number Puzzle 3x3 (was Level 2)
  - Game 5: 4x4 Sudoku (was Level 7)
  - Game 6: Equation Puzzle (was Level 6)
  - Game 7: Logic Grid (was Level 4)

### Added

- **GameProgress Model**: New data model (`GameProgress.java`) tracking completion status, completion count, best time, and last played timestamp for each game.
- **GameProgressStore**: New persistence layer (`GameProgressStore.java`) using SharedPreferences to store and retrieve game progress data.
- **Best Time Display**: Game Selection screen now displays formatted best times (e.g., "Best: 01:12") for completed games.
- **Completion Count**: Tracks how many times each game has been completed (useful for replayable games).
- **Last Played Timestamp**: Records when each game was last played.
- **Legacy Data Migration**: Automatically migrates existing `level_*` completion and best time data to new `game_*` format without data loss.
- **Category Subtitles**: Game Selection screen now shows category labels (Spatial Navigation, Ingredient Merging, Circuit Wiring, Sliding Tiles, Logic Puzzle, Math Equations, Deductive Reasoning) below each game title.

### Technical Details

- **New Files**:
  - `GameProgress.java` — Data model for game progress
  - `GameProgressStore.java` — SharedPreferences-based persistence with migration
- **Modified Files**:
  - `GameActivity.java` — Updated to use GameProgressStore for completion recording
  - `LevelSelectionActivity.java` — Updated to display game labels, best times, and completion status
  - `activity_level_selection.xml` — Added subtitle TextViews for category labels
  - `strings.xml` (English, zh-rCN, zh-rTW) — Updated all level/game strings with new terminology
- **Backward Compatibility**: Legacy `level_*` keys are maintained during transition; migration is one-time and controlled by a flag.

### Migration Notes

- Existing user progress is preserved through automatic migration from `level_*` to `game_*` keys.
- Migration flag (`game_progress_migration_v1`) ensures migration runs only once.
- Legacy keys are kept for safety during the transition period.
- No user action required; migration happens automatically on first app launch after update.

---

## [1.3.0] - 2026-12-24

### Added

- **Three New Puzzle Levels**: Added Level 5 (Circuit Connect), Level 6 (Equation Puzzle), and Level 7 (4×4 Sudoku), bringing the game to seven levels.
- **Language Selection**: Added in-app language choices for System, English, Simplified Chinese, and Traditional Chinese.

### Changed

- **Settings**: Redesigned the settings screen with larger switches and clearer sections for audio, vibration, appearance, and language.
- **Level Selection & Statistics**: Expanded progress tracking and completion statistics to include all seven levels.
- **Java Compilation**: Updated the compiler source and target arguments to Java 25; the Gradle compile options are set to Java 21.

---

## [1.2.0] - 2026-12-23

### Added

- **Generated Level 3 Mazes**: Level 3 now generates mazes and verifies there is a path from the player's position to the goal, including when restoring a saved game. Added unit tests for maze generation and solvability.

### Changed

- **Build JDK**: Updated the Gradle daemon toolchain to Java 25.

---

## [1.1.0] - Recent Updates & Bug Fixes

### Fixed

- **Level 1 Layout & Text Clarity**: Fixed layout constraints in `activity_level1.xml` (resolved overlapping elements between restart button and ingredients label) and improved ingredient chip text size (`16sp`), bold weight, and padding for maximum readability.
- **Level Progression Unlock Bug**: Fixed an issue where completing Level 1 did not immediately unlock Level 2 on the Level Selection screen. Added `onResume()` refresh logic to `LevelSelectionActivity` and `StatisticsActivity` to ensure UI state updates instantly upon returning from gameplay.
- **Statistics Table Layout**: Optimized `activity_statistics.xml` for mobile screens by implementing `shrinkColumns`, `stretchColumns`, and explicit column weights (`layout_weight`), ensuring the statistics table fits cleanly without horizontal text clipping or awkward wrapping.

### Changed

- **Level Access Policy**: Removed the requirement that players must complete the previous level before playing subsequent levels—all levels are now unlocked by default from the Level Selection screen.

---

## [1.0.0] - Initial Release

### Features

- **Level 1 (Mini Merge)**: Recipe-based ingredient combination puzzle featuring adjustable difficulty levels (Easy, Normal, Hard) and timer tracking.
- **Level 2 (3x3 Sliding Puzzle)**: Classic number tile sliding puzzle with solvable state verification, shuffle logic, and move tracking.
- **Level 3 (Mini Maze)**: D-pad directional navigation maze puzzle from start to finish.
- **Level 4 (Logic Grid)**: Deductive reasoning logic puzzle using clues and item selection.
- **Level Selection & Progress**: Interactive level selection menu with unlock progression based on completion, progress counter (X/4), and completion badges/timers.
- **Statistics Dashboard**: Detailed breakdown of completion status and fastest completion times for all levels with reset functionality.
- **Settings & Audio**: Sound effects (`win_sound.wav`, `fail_sound.wav`, `merge_sound.wav`), vibration feedback, and theme controls.
- **Edge-to-Edge UI**: Modern edge-to-edge support across all activities utilizing WindowInsets compat.
- **Mid-game Persistence**: Automatic saving and restoring of game state across lifecycle pauses.
