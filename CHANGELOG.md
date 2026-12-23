# Changelog

All notable changes to the **TCPuzzle** project will be documented in this file.

## [1.2.0] - 2026-12-23

### Added

- **Generated Level 3 Mazes**: Level 3 now generates mazes and verifies there is a path from the player's position to the goal, including when restoring a saved game. Added unit tests for maze generation and solvability.

### Changed

- **Build JDK**: Updated the Gradle daemon toolchain to Java 25. Java source and target compatibility remain Java 17.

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
