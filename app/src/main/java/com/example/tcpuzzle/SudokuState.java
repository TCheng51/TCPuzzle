package com.example.tcpuzzle;

import java.util.Arrays;

/**
 * State holder and conflict validator for Level 7: 4x4 Sudoku.
 * Grid is 4x4 (16 cells) divided into four 2x2 boxes.
 * 0 represents an empty cell; values 1..4 are filled digits.
 */
public class SudokuState {

    public static final int GRID_SIZE = 4;
    public static final int BOX_SIZE = 2;
    public static final int CELL_COUNT = GRID_SIZE * GRID_SIZE;

    /**
     * Pre-seeded unique-solution 4x4 Sudoku puzzle with 7 locked clues.
     *
     * Initial:        Solution:
     *   1 . | . 4       1 2 | 3 4
     *   . 4 | 1 .       3 4 | 1 2
     *   ----+----       ----+----
     *   . 1 | . .       2 1 | 4 3
     *   4 . | 2 .       4 3 | 2 1
     */
    public static final int[] INITIAL_CLUES = {
            1, 0, 0, 4,
            0, 4, 1, 0,
            0, 1, 0, 0,
            4, 0, 2, 0
    };

    public static final int[] SOLUTION = {
            1, 2, 3, 4,
            3, 4, 1, 2,
            2, 1, 4, 3,
            4, 3, 2, 1
    };

    private final int[] board = new int[CELL_COUNT];
    private final boolean[] locked = new boolean[CELL_COUNT];
    private final boolean[] conflicts = new boolean[CELL_COUNT];

    private int selectedCell = -1;
    private int timerSeconds = 0;
    private int moveCount = 0;
    private boolean isCompleted = false;
    private Runnable onLevelComplete;

    public SudokuState() {
        reset();
    }

    public void setOnLevelComplete(Runnable onLevelComplete) {
        this.onLevelComplete = onLevelComplete;
    }

    public int getValue(int index) {
        return board[index];
    }

    public int[] getBoard() {
        return Arrays.copyOf(board, board.length);
    }

    public boolean isLocked(int index) {
        return locked[index];
    }

    public boolean hasConflict(int index) {
        return conflicts[index];
    }

    public int getSelectedCell() {
        return selectedCell;
    }

    public int getTimerSeconds() {
        return timerSeconds;
    }

    public void setTimerSeconds(int timerSeconds) {
        this.timerSeconds = Math.max(0, timerSeconds);
    }

    public int getMoveCount() {
        return moveCount;
    }

    public boolean isCompleted() {
        return isCompleted;
    }

    /**
     * Returns true if {@code index} shares a row, column, or 2x2 box with the selected cell.
     */
    public boolean isHighlightedWithSelection(int index) {
        if (selectedCell < 0 || selectedCell >= CELL_COUNT || index < 0 || index >= CELL_COUNT) {
            return false;
        }
        int sr = selectedCell / GRID_SIZE;
        int sc = selectedCell % GRID_SIZE;
        int r = index / GRID_SIZE;
        int c = index % GRID_SIZE;
        boolean sameRow = r == sr;
        boolean sameCol = c == sc;
        boolean sameBox = (r / BOX_SIZE == sr / BOX_SIZE) && (c / BOX_SIZE == sc / BOX_SIZE);
        return sameRow || sameCol || sameBox;
    }

    /**
     * Selects an editable cell. Locked clues cannot be selected for editing.
     *
     * @return true if selection changed.
     */
    public boolean selectCell(int index) {
        if (isCompleted || index < 0 || index >= CELL_COUNT || locked[index]) {
            return false;
        }
        selectedCell = index;
        return true;
    }

    /**
     * Enters a digit (1..4) or erases (0) the currently selected editable cell.
     *
     * @return true if the board changed.
     */
    public boolean setSelectedValue(int value) {
        if (isCompleted || selectedCell < 0 || selectedCell >= CELL_COUNT || locked[selectedCell]) {
            return false;
        }
        if (value < 0 || value > GRID_SIZE) {
            return false;
        }
        if (board[selectedCell] == value) {
            return false;
        }
        board[selectedCell] = value;
        moveCount++;
        recalculateConflicts();
        if (checkWin()) {
            isCompleted = true;
            selectedCell = -1;
            if (onLevelComplete != null) {
                onLevelComplete.run();
            }
        }
        return true;
    }

    public boolean eraseSelected() {
        return setSelectedValue(0);
    }

    /**
     * Resets the puzzle to the initial locked clues.
     */
    public void reset() {
        for (int i = 0; i < CELL_COUNT; i++) {
            board[i] = INITIAL_CLUES[i];
            locked[i] = INITIAL_CLUES[i] != 0;
        }
        selectedCell = -1;
        timerSeconds = 0;
        moveCount = 0;
        isCompleted = false;
        recalculateConflicts();
    }

    public void restoreState(int[] savedBoard, int savedMoves, int savedTimerSeconds) {
        reset();
        if (savedBoard != null && savedBoard.length == CELL_COUNT) {
            for (int i = 0; i < CELL_COUNT; i++) {
                if (!locked[i] && savedBoard[i] >= 0 && savedBoard[i] <= GRID_SIZE) {
                    board[i] = savedBoard[i];
                }
            }
        }
        this.moveCount = Math.max(0, savedMoves);
        this.timerSeconds = Math.max(0, savedTimerSeconds);
        recalculateConflicts();
        this.isCompleted = checkWin();
    }

    /**
     * Sets explicit board values (keeping INITIAL_CLUES lock mask unless specified).
     * Useful for unit testing conflict detection and win conditions.
     */
    public void setBoardForTest(int[] newBoard) {
        if (newBoard == null || newBoard.length != CELL_COUNT) {
            throw new IllegalArgumentException("Expected " + CELL_COUNT + " cells");
        }
        System.arraycopy(newBoard, 0, board, 0, CELL_COUNT);
        recalculateConflicts();
        isCompleted = checkWin();
    }

    /**
     * Flags every cell participating in a duplicate value in the same row, column, or 2x2 box.
     */
    public void recalculateConflicts() {
        Arrays.fill(conflicts, false);
        for (int i = 0; i < CELL_COUNT; i++) {
            int val = board[i];
            if (val == 0) {
                continue;
            }
            int r1 = i / GRID_SIZE;
            int c1 = i % GRID_SIZE;
            int b1r = r1 / BOX_SIZE;
            int b1c = c1 / BOX_SIZE;

            for (int j = i + 1; j < CELL_COUNT; j++) {
                if (board[j] != val) {
                    continue;
                }
                int r2 = j / GRID_SIZE;
                int c2 = j % GRID_SIZE;
                int b2r = r2 / BOX_SIZE;
                int b2c = c2 / BOX_SIZE;

                if (r1 == r2 || c1 == c2 || (b1r == b2r && b1c == b2c)) {
                    conflicts[i] = true;
                    conflicts[j] = true;
                }
            }
        }
    }

    public int getConflictCount() {
        int count = 0;
        for (boolean c : conflicts) {
            if (c) {
                count++;
            }
        }
        return count;
    }

    public int getFilledCount() {
        int count = 0;
        for (int v : board) {
            if (v != 0) {
                count++;
            }
        }
        return count;
    }

    public boolean checkWin() {
        for (int i = 0; i < CELL_COUNT; i++) {
            if (board[i] == 0 || conflicts[i]) {
                return false;
            }
        }
        return true;
    }

    /**
     * Counts valid solutions for a given 4x4 grid up to {@code limit}.
     * Used in unit tests to verify the pre-seeded puzzle has a unique solution.
     */
    public static int countSolutions(int[] grid, int limit) {
        int[] copy = Arrays.copyOf(grid, CELL_COUNT);
        return solveCount(copy, 0, limit);
    }

    private static int solveCount(int[] grid, int idx, int limit) {
        while (idx < CELL_COUNT && grid[idx] != 0) {
            idx++;
        }
        if (idx == CELL_COUNT) {
            return 1;
        }
        int r = idx / GRID_SIZE;
        int c = idx % GRID_SIZE;
        int br = (r / BOX_SIZE) * BOX_SIZE;
        int bc = (c / BOX_SIZE) * BOX_SIZE;

        int found = 0;
        for (int val = 1; val <= GRID_SIZE; val++) {
            if (canPlace(grid, r, c, br, bc, val)) {
                grid[idx] = val;
                found += solveCount(grid, idx + 1, limit - found);
                grid[idx] = 0;
                if (found >= limit) {
                    return found;
                }
            }
        }
        return found;
    }

    private static boolean canPlace(int[] grid, int r, int c, int br, int bc, int val) {
        for (int k = 0; k < GRID_SIZE; k++) {
            if (grid[r * GRID_SIZE + k] == val || grid[k * GRID_SIZE + c] == val) {
                return false;
            }
        }
        for (int dr = 0; dr < BOX_SIZE; dr++) {
            for (int dc = 0; dc < BOX_SIZE; dc++) {
                if (grid[(br + dr) * GRID_SIZE + (bc + dc)] == val) {
                    return false;
                }
            }
        }
        return true;
    }
}
