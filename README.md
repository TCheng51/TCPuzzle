# TCPuzzle

TCPuzzle is a simple Android puzzle game app with 4 mini-games, settings, and score tracking.

## Features

### 4 Puzzle Levels
All 4 levels are open from the Level Selection screen:

1. **Level 1: Mini Merge**
   - Pick ingredients and add them to the teapot (up to 4 items), then tap **Brew** to make the target drink.
   - Some drinks (like a Latte) need two steps: mix Milk + Coffee first, then add another Coffee.
   - Difficulty in Settings changes how many recipes you need to finish:
     - **Easy**: 3 recipes
     - **Normal**: 5 recipes
     - **Hard**: 7 recipes

2. **Level 2: Number Puzzle (3x3)**
   - Tap tiles next to the empty space to slide them and put the numbers **1 to 8** in order.
   - Use **Shuffle** to mix the board or **Restart Level** to start over.

3. **Level 3: Mini Maze**
   - Move the leaf from the bottom-left start cell to the top-right goal cell using the **Up**, **Down**, **Left**, and **Right** buttons.
   - Each game uses a generated maze that is checked to ensure the goal is reachable.
   - Includes a timer and a **Pause / Resume** button.

4. **Level 4: Logic Grid**
   - Read the story and 4 clues, then match each person (Amy, Ben, Cody, Dana) to the right item.
   - Tap **Hint** if you need help, then tap **Submit** to check your answer.

### Other App Features
- **Settings**: Turn sound effects and vibration on or off, switch between light and dark theme, and pick the difficulty level.
- **Statistics**: View which levels you finished and your fastest completion time (in seconds), or reset all saved stats.
- **Auto-Save**: Your progress in a level is saved when you leave the screen and restored when you come back.
- **Languages**: Supports English, Simplified Chinese (`zh-rCN`), and Traditional Chinese (`zh-rTW`).

## Tech Details

- **Language**: Java (source and target compatibility: Java 17)
- **Build JDK**: Java 25 (Gradle daemon toolchain)
- **Min SDK**: 26 (Android 8.0)
- **Compile / Target SDK**: 36
- **Build Tool**: Gradle (Android Gradle Plugin 9.5.3)

## How to Build and Run

1. Open the `TCPuzzle` folder in **Android Studio**.
2. Wait for Gradle sync to finish.
3. Choose an Android emulator or connected phone, then click **Run**.

Or run from the terminal in the project root:

```bash
# Windows
.\gradlew.bat assembleDebug

# macOS / Linux
./gradlew assembleDebug
```

## How to Run Tests

Run the unit tests from the project root:

```bash
# Windows
.\gradlew.bat testDebugUnitTest

# macOS / Linux
./gradlew testDebugUnitTest
```

## Project Structure

- `app/src/main/java/com/example/tcpuzzle/` — Activities (`MainActivity`, `LevelSelectionActivity`, `SettingsActivity`, `StatisticsActivity`, `GameActivity`, `Level1Activity`–`Level4Activity`) and game logic (`Board`, `LogicPuzzle`, `MazeGenerator`, `MergeLogic`, `RecipeBook`, including the `Recipe` model)
- `app/src/main/res/` — Layouts, drawables, sound effects (`res/raw/`), and translations (`values/`, `values-zh-rCN/`, `values-zh-rTW/`)
- `app/src/test/java/com/example/tcpuzzle/` — JUnit unit tests
