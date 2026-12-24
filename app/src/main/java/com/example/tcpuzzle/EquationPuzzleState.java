package com.example.tcpuzzle;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

/**
 * State holder and integer-only evaluator for Level 6: Equation Puzzle.
 * Strictly evaluates left-to-right with explicit parentheses:
 *   ((N0 op0 N1) op1 N2) op2 N3 = target
 */
public class EquationPuzzleState {

    public static final int NUMBER_SLOT_COUNT = 4;
    public static final int OP_SLOT_COUNT = 3;

    public static final char OP_NONE = '\0';
    public static final char OP_ADD = '+';
    public static final char OP_SUB = '-';
    public static final char OP_MUL = '*';
    public static final char OP_DIV = '/';
    public static final char[] ALLOWED_OPERATORS = {OP_ADD, OP_SUB, OP_MUL, OP_DIV};

    public static final class Puzzle {
        public final int[] numbers;
        public final int target;

        public Puzzle(int[] numbers, int target) {
            this.numbers = Arrays.copyOf(numbers, numbers.length);
            this.target = target;
        }
    }

    public static final Puzzle[] PUZZLES = {
            new Puzzle(new int[]{2, 3, 5, 8}, 24),   // e.g., ((3 + 5) * 2) + 8 = 24
            new Puzzle(new int[]{2, 4, 6, 8}, 20),   // e.g., ((8 + 6) - 4) * 2 = 20
            new Puzzle(new int[]{1, 2, 5, 6}, 24)    // e.g., ((5 - 2) + 1) * 6 = 24
    };

    public enum EvalStatus {
        INCOMPLETE,
        VALID,
        DIVISION_BY_ZERO,
        NON_INTEGER_DIVISION
    }

    public static final class EvalResult {
        public final EvalStatus status;
        public final Integer value;
        public final int errorOpIndex; // -1 if none
        public final String errorDetail;

        public EvalResult(EvalStatus status, Integer value, int errorOpIndex, String errorDetail) {
            this.status = status;
            this.value = value;
            this.errorOpIndex = errorOpIndex;
            this.errorDetail = errorDetail;
        }
    }

    private static final class UndoEntry {
        final boolean isNumberSlot;
        final int slotIndex;
        final int previousValue; // pool index for number slot, or char code for operator slot

        UndoEntry(boolean isNumberSlot, int slotIndex, int previousValue) {
            this.isNumberSlot = isNumberSlot;
            this.slotIndex = slotIndex;
            this.previousValue = previousValue;
        }
    }

    private int puzzleIndex = 0;
    private int[] numberPool = Arrays.copyOf(PUZZLES[0].numbers, NUMBER_SLOT_COUNT);
    private int target = PUZZLES[0].target;

    // Each number slot stores the index into numberPool (0..3), or -1 if empty.
    private final int[] numberSlotPoolIndices = new int[NUMBER_SLOT_COUNT];
    // Each operator slot stores '+', '-', '*', '/', or OP_NONE.
    private final char[] opSlots = new char[OP_SLOT_COUNT];
    private final Deque<UndoEntry> undoStack = new ArrayDeque<>();

    // Selection tracks which slot the player is currently filling.
    private boolean selectingNumberSlot = true;
    private int selectedSlotIndex = 0;

    private int timerSeconds = 0;
    private int moveCount = 0;
    private boolean isCompleted = false;
    private Runnable onLevelComplete;

    public EquationPuzzleState() {
        reset(0);
    }

    public void setOnLevelComplete(Runnable onLevelComplete) {
        this.onLevelComplete = onLevelComplete;
    }

    public int getPuzzleIndex() {
        return puzzleIndex;
    }

    public int[] getNumberPool() {
        return Arrays.copyOf(numberPool, numberPool.length);
    }

    public int getTarget() {
        return target;
    }

    public int getNumberSlotPoolIndex(int slotIndex) {
        return numberSlotPoolIndices[slotIndex];
    }

    public Integer getNumberSlotValue(int slotIndex) {
        int poolIdx = numberSlotPoolIndices[slotIndex];
        return poolIdx >= 0 ? numberPool[poolIdx] : null;
    }

    public char getOpSlot(int opIndex) {
        return opSlots[opIndex];
    }

    public boolean isPoolIndexUsed(int poolIndex) {
        for (int idx : numberSlotPoolIndices) {
            if (idx == poolIndex) {
                return true;
            }
        }
        return false;
    }

    public boolean isSelectingNumberSlot() {
        return selectingNumberSlot;
    }

    public int getSelectedSlotIndex() {
        return selectedSlotIndex;
    }

    public boolean canUndo() {
        return !undoStack.isEmpty() && !isCompleted;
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

    public void selectNumberSlot(int slotIndex) {
        if (isCompleted || slotIndex < 0 || slotIndex >= NUMBER_SLOT_COUNT) {
            return;
        }
        selectingNumberSlot = true;
        selectedSlotIndex = slotIndex;
    }

    public void selectOpSlot(int opIndex) {
        if (isCompleted || opIndex < 0 || opIndex >= OP_SLOT_COUNT) {
            return;
        }
        selectingNumberSlot = false;
        selectedSlotIndex = opIndex;
    }

    /**
     * Places a pooled number into the selected number slot (or the first empty number slot).
     * If that pool tile is already in another slot, it is ignored until removed.
     */
    public boolean placeNumberFromPool(int poolIndex) {
        if (isCompleted || poolIndex < 0 || poolIndex >= NUMBER_SLOT_COUNT) {
            return false;
        }
        if (isPoolIndexUsed(poolIndex)) {
            return false;
        }

        int targetSlot = selectingNumberSlot ? selectedSlotIndex : findFirstEmptyNumberSlot();
        if (targetSlot < 0) {
            return false;
        }

        int prev = numberSlotPoolIndices[targetSlot];
        undoStack.push(new UndoEntry(true, targetSlot, prev));
        numberSlotPoolIndices[targetSlot] = poolIndex;
        moveCount++;
        advanceSelectionAfterFill(true, targetSlot);
        checkCompletion();
        return true;
    }

    /**
     * Places an operator into the selected operator slot (or the first empty operator slot).
     */
    public boolean placeOperator(char op) {
        if (isCompleted || !isAllowedOperator(op)) {
            return false;
        }

        int targetSlot = !selectingNumberSlot ? selectedSlotIndex : findFirstEmptyOpSlot();
        if (targetSlot < 0) {
            return false;
        }

        char prev = opSlots[targetSlot];
        undoStack.push(new UndoEntry(false, targetSlot, prev));
        opSlots[targetSlot] = op;
        moveCount++;
        advanceSelectionAfterFill(false, targetSlot);
        checkCompletion();
        return true;
    }

    public boolean clearNumberSlot(int slotIndex) {
        if (isCompleted || slotIndex < 0 || slotIndex >= NUMBER_SLOT_COUNT) {
            return false;
        }
        int prev = numberSlotPoolIndices[slotIndex];
        if (prev == -1) {
            selectingNumberSlot = true;
            selectedSlotIndex = slotIndex;
            return false;
        }
        undoStack.push(new UndoEntry(true, slotIndex, prev));
        numberSlotPoolIndices[slotIndex] = -1;
        selectingNumberSlot = true;
        selectedSlotIndex = slotIndex;
        moveCount++;
        return true;
    }

    public boolean clearOpSlot(int opIndex) {
        if (isCompleted || opIndex < 0 || opIndex >= OP_SLOT_COUNT) {
            return false;
        }
        char prev = opSlots[opIndex];
        if (prev == OP_NONE) {
            selectingNumberSlot = false;
            selectedSlotIndex = opIndex;
            return false;
        }
        undoStack.push(new UndoEntry(false, opIndex, prev));
        opSlots[opIndex] = OP_NONE;
        selectingNumberSlot = false;
        selectedSlotIndex = opIndex;
        moveCount++;
        return true;
    }

    public boolean undo() {
        if (isCompleted || undoStack.isEmpty()) {
            return false;
        }
        UndoEntry entry = undoStack.pop();
        if (entry.isNumberSlot) {
            numberSlotPoolIndices[entry.slotIndex] = entry.previousValue;
            selectingNumberSlot = true;
            selectedSlotIndex = entry.slotIndex;
        } else {
            opSlots[entry.slotIndex] = (char) entry.previousValue;
            selectingNumberSlot = false;
            selectedSlotIndex = entry.slotIndex;
        }
        moveCount++;
        return true;
    }

    /**
     * Clears all placed numbers and operators while keeping the current puzzle and timer.
     */
    public void clearAllSlots() {
        if (isCompleted) {
            return;
        }
        Arrays.fill(numberSlotPoolIndices, -1);
        Arrays.fill(opSlots, OP_NONE);
        undoStack.clear();
        selectingNumberSlot = true;
        selectedSlotIndex = 0;
    }

    /**
     * Resets the current puzzle (clearing slots, moves, timer, and completion state).
     */
    public void reset() {
        reset(puzzleIndex);
    }

    public void reset(int newPuzzleIndex) {
        int safeIndex = Math.floorMod(newPuzzleIndex, PUZZLES.length);
        this.puzzleIndex = safeIndex;
        this.numberPool = Arrays.copyOf(PUZZLES[safeIndex].numbers, NUMBER_SLOT_COUNT);
        this.target = PUZZLES[safeIndex].target;
        Arrays.fill(numberSlotPoolIndices, -1);
        Arrays.fill(opSlots, OP_NONE);
        undoStack.clear();
        selectingNumberSlot = true;
        selectedSlotIndex = 0;
        timerSeconds = 0;
        moveCount = 0;
        isCompleted = false;
    }

    public void restoreState(int savedPuzzleIndex, int[] savedNumberIndices, char[] savedOps,
                             int savedMoves, int savedTimerSeconds) {
        reset(savedPuzzleIndex);
        if (savedNumberIndices != null && savedNumberIndices.length == NUMBER_SLOT_COUNT) {
            System.arraycopy(savedNumberIndices, 0, numberSlotPoolIndices, 0, NUMBER_SLOT_COUNT);
        }
        if (savedOps != null && savedOps.length == OP_SLOT_COUNT) {
            System.arraycopy(savedOps, 0, opSlots, 0, OP_SLOT_COUNT);
        }
        this.moveCount = Math.max(0, savedMoves);
        this.timerSeconds = Math.max(0, savedTimerSeconds);
        selectNextEmptySlot();
        EvalResult eval = evaluate();
        this.isCompleted = eval.status == EvalStatus.VALID && eval.value != null && eval.value == target;
    }

    /**
     * Evaluates ((N0 op0 N1) op1 N2) op2 N3 using strict integer-only arithmetic.
     */
    public EvalResult evaluate() {
        for (int i = 0; i < NUMBER_SLOT_COUNT; i++) {
            if (numberSlotPoolIndices[i] < 0) {
                return new EvalResult(EvalStatus.INCOMPLETE, null, -1, null);
            }
        }
        for (int i = 0; i < OP_SLOT_COUNT; i++) {
            if (opSlots[i] == OP_NONE) {
                return new EvalResult(EvalStatus.INCOMPLETE, null, -1, null);
            }
        }

        int acc = numberPool[numberSlotPoolIndices[0]];
        for (int i = 0; i < OP_SLOT_COUNT; i++) {
            int rhs = numberPool[numberSlotPoolIndices[i + 1]];
            char op = opSlots[i];
            if (op == OP_DIV) {
                if (rhs == 0) {
                    return new EvalResult(
                            EvalStatus.DIVISION_BY_ZERO,
                            null,
                            i,
                            acc + " ÷ 0 is undefined"
                    );
                }
                if (acc % rhs != 0) {
                    return new EvalResult(
                            EvalStatus.NON_INTEGER_DIVISION,
                            null,
                            i,
                            acc + " ÷ " + rhs + " is not an integer"
                    );
                }
                acc = acc / rhs;
            } else if (op == OP_ADD) {
                acc = acc + rhs;
            } else if (op == OP_SUB) {
                acc = acc - rhs;
            } else if (op == OP_MUL) {
                acc = acc * rhs;
            } else {
                return new EvalResult(EvalStatus.INCOMPLETE, null, -1, null);
            }
        }

        return new EvalResult(EvalStatus.VALID, acc, -1, null);
    }

    public int[] getNumberSlotPoolIndices() {
        return Arrays.copyOf(numberSlotPoolIndices, numberSlotPoolIndices.length);
    }

    public char[] getOpSlots() {
        return Arrays.copyOf(opSlots, opSlots.length);
    }

    public static String formatOperator(char op) {
        switch (op) {
            case OP_ADD:
                return "+";
            case OP_SUB:
                return "−";
            case OP_MUL:
                return "×";
            case OP_DIV:
                return "÷";
            default:
                return "?";
        }
    }

    public static boolean isAllowedOperator(char op) {
        for (char allowed : ALLOWED_OPERATORS) {
            if (allowed == op) {
                return true;
            }
        }
        return false;
    }

    private void checkCompletion() {
        EvalResult result = evaluate();
        if (result.status == EvalStatus.VALID && result.value != null && result.value == target) {
            isCompleted = true;
            if (onLevelComplete != null) {
                onLevelComplete.run();
            }
        }
    }

    private void advanceSelectionAfterFill(boolean filledNumber, int index) {
        if (filledNumber) {
            // Prefer the operator slot right after this number if empty.
            if (index < OP_SLOT_COUNT && opSlots[index] == OP_NONE) {
                selectingNumberSlot = false;
                selectedSlotIndex = index;
                return;
            }
        } else {
            // Prefer the number slot right after this operator if empty.
            if (index + 1 < NUMBER_SLOT_COUNT && numberSlotPoolIndices[index + 1] < 0) {
                selectingNumberSlot = true;
                selectedSlotIndex = index + 1;
                return;
            }
        }
        selectNextEmptySlot();
    }

    private void selectNextEmptySlot() {
        int emptyNum = findFirstEmptyNumberSlot();
        if (emptyNum >= 0) {
            selectingNumberSlot = true;
            selectedSlotIndex = emptyNum;
            return;
        }
        int emptyOp = findFirstEmptyOpSlot();
        if (emptyOp >= 0) {
            selectingNumberSlot = false;
            selectedSlotIndex = emptyOp;
        }
    }

    private int findFirstEmptyNumberSlot() {
        for (int i = 0; i < NUMBER_SLOT_COUNT; i++) {
            if (numberSlotPoolIndices[i] < 0) {
                return i;
            }
        }
        return -1;
    }

    private int findFirstEmptyOpSlot() {
        for (int i = 0; i < OP_SLOT_COUNT; i++) {
            if (opSlots[i] == OP_NONE) {
                return i;
            }
        }
        return -1;
    }
}
