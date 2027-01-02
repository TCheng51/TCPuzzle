# TCPuzzle

TCPuzzle is a simple Android puzzle game app with 7 mini-games, settings, and score tracking.

## Features

### 7 Puzzle Games
All 7 games are open from the Game Selection screen:

1. **Game 1: Mini Maze**
   - Move the leaf from the bottom-left start cell to the top-right goal cell using the **Up**, **Down**, **Left**, and **Right** buttons.
   - Each game uses a generated maze that is checked to ensure the goal is reachable.
   - Includes a timer and a **Pause / Resume** button.

2. **Game 2: Mini Merge**
   - Pick ingredients and add them to the teapot (up to 4 items), then tap **Brew** to make the target drink.
   - Some drinks (like a Latte) need two steps: mix Milk + Coffee first, then add another Coffee.
   - Finish 5 recipes to complete the game.

3. **Game 3: Circuit Connect**
   - Rotate wire tiles to connect the power source to both bulbs.
   - Track your time, moves, and powered bulbs as you solve the circuit.

4. **Game 4: Number Puzzle (3x3)**
   - Tap tiles next to the empty space to slide them and put the numbers **1 to 8** in order.
   - Use **Shuffle** to mix the board or **Restart** to start over.

5. **Game 5: 4×4 Sudoku**
   - Fill the grid with digits **1 to 4** so each row, column, and 2×2 box contains no duplicates.
   - Enter digits with the number pad and use **Erase** to clear a cell.

6. **Game 6: Equation Puzzle**
   - Arrange four numbers and choose addition, subtraction, multiplication, or division to reach the target.
   - Use each number once; equations are evaluated left-to-right with integer division.

7. **Game 7: Logic Grid**
   - Solve a randomized matching puzzle by using its story and clues to assign a unique item to each person.
   - Tap **Hint** if you need help, then tap **Submit** to check your answer.

### Progress Tracking
- **Completion Status**: Each game tracks whether it has been completed.
- **Best Times**: Records and displays the fastest completion time for each game.
- **Completion Count**: Tracks how many times each game has been completed.
- **Persistent Storage**: Progress is saved locally and survives app restarts.
- **Migration Support**: Automatically migrates legacy level data to the new game format.

### Other App Features
- **Settings**: Turn sound effects and vibration on or off, and switch between light and dark theme. The theme choice is remembered across app restarts.
- **Language Selection**: Choose System, English, Simplified Chinese, or Traditional Chinese.
- **Statistics**: View completion status and fastest completion times for all seven games, or reset all saved stats.
- **Auto-Save**: Your progress in a game is saved when you leave the screen and restored when you come back.

## Tech Details

- **Language**: Java (compiler source and target arguments: Java 21; Gradle compile options: Java 21)
- **Build JDK**: Java 25 (Gradle daemon toolchain)
- **Min SDK**: 26 (Android 8.0)
- **Compile / Target SDK**: 37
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

- `app/src/main/java/com/example/tcpuzzle/` — Activities (`MainActivity`, `LevelSelectionActivity`, `SettingsActivity`, `StatisticsActivity`, `GameActivity`, `Level1Activity`–`Level7Activity`) and game logic/state (`Board`, `CircuitConnectState`, `EquationPuzzleState`, `GameProgress`, `GameProgressStore`, `LogicPuzzle`, `MazeGenerator`, `MergeLogic`, `RecipeBook`, `SudokuState`)
- `app/src/main/res/` — Layouts, drawables, sound effects (`res/raw/`), and translations (`values/`, `values-zh-rCN/`, `values-zh-rTW/`)
- `app/src/test/java/com/example/tcpuzzle/` — JUnit unit tests
