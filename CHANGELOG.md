# Changelog

All notable changes to the **TCPuzzle** project will be documented in this file.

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
