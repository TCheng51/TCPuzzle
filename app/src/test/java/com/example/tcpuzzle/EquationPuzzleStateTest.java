package com.example.tcpuzzle;

import org.junit.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class EquationPuzzleStateTest {

    @Test
    public void multipleValidSolutionsCompleteDefaultPuzzle() {
        // Pool: [2, 3, 5, 8], Target: 24
        // Solution A: ((3 + 5) * 2) + 8 = 24
        EquationPuzzleState stateA = new EquationPuzzleState();
        AtomicInteger callsA = new AtomicInteger(0);
        stateA.setOnLevelComplete(callsA::incrementAndGet);

        stateA.placeNumberFromPool(1); // 3
        stateA.placeOperator(EquationPuzzleState.OP_ADD);
        stateA.placeNumberFromPool(2); // 5
        stateA.placeOperator(EquationPuzzleState.OP_MUL);
        stateA.placeNumberFromPool(0); // 2
        stateA.placeOperator(EquationPuzzleState.OP_ADD);
        stateA.placeNumberFromPool(3); // 8

        EquationPuzzleState.EvalResult resA = stateA.evaluate();
        assertEquals(EquationPuzzleState.EvalStatus.VALID, resA.status);
        assertEquals(Integer.valueOf(24), resA.value);
        assertTrue(stateA.isCompleted());
        assertEquals(1, callsA.get());

        // Solution B: ((8 * 2) + 5) + 3 = 24
        EquationPuzzleState stateB = new EquationPuzzleState();
        stateB.placeNumberFromPool(3); // 8
        stateB.placeOperator(EquationPuzzleState.OP_MUL);
        stateB.placeNumberFromPool(0); // 2
        stateB.placeOperator(EquationPuzzleState.OP_ADD);
        stateB.placeNumberFromPool(2); // 5
        stateB.placeOperator(EquationPuzzleState.OP_ADD);
        stateB.placeNumberFromPool(1); // 3

        assertTrue(stateB.isCompleted());
        assertEquals(Integer.valueOf(24), stateB.evaluate().value);
    }

    @Test
    public void nonIntegerDivisionIsRejectedWithErrorOpIndex() {
        EquationPuzzleState state = new EquationPuzzleState();
        // ((8 / 3) + 2) + 5 -> op 0 is non-integer division
        state.placeNumberFromPool(3); // 8
        state.placeOperator(EquationPuzzleState.OP_DIV);
        state.placeNumberFromPool(1); // 3
        state.placeOperator(EquationPuzzleState.OP_ADD);
        state.placeNumberFromPool(0); // 2
        state.placeOperator(EquationPuzzleState.OP_ADD);
        state.placeNumberFromPool(2); // 5

        EquationPuzzleState.EvalResult eval = state.evaluate();
        assertEquals(EquationPuzzleState.EvalStatus.NON_INTEGER_DIVISION, eval.status);
        assertNull(eval.value);
        assertEquals(0, eval.errorOpIndex);
        assertNotNull(eval.errorDetail);
        assertFalse(state.isCompleted());
    }

    @Test
    public void exactIntegerDivisionIsAllowed() {
        EquationPuzzleState state = new EquationPuzzleState();
        // ((8 / 2) * 5) + 3 = 23
        state.placeNumberFromPool(3); // 8
        state.placeOperator(EquationPuzzleState.OP_DIV);
        state.placeNumberFromPool(0); // 2
        state.placeOperator(EquationPuzzleState.OP_MUL);
        state.placeNumberFromPool(2); // 5
        state.placeOperator(EquationPuzzleState.OP_ADD);
        state.placeNumberFromPool(1); // 3

        EquationPuzzleState.EvalResult eval = state.evaluate();
        assertEquals(EquationPuzzleState.EvalStatus.VALID, eval.status);
        assertEquals(Integer.valueOf(23), eval.value);
        assertEquals(-1, eval.errorOpIndex);
        assertFalse(state.isCompleted());
    }

    @Test
    public void undoAndClearAndResetBehaveProperly() {
        EquationPuzzleState state = new EquationPuzzleState();
        assertFalse(state.undo());

        assertTrue(state.placeNumberFromPool(0)); // 2
        assertFalse("Same pool tile cannot be reused", state.placeNumberFromPool(0));
        assertTrue(state.placeOperator(EquationPuzzleState.OP_ADD));
        assertEquals(2, state.getMoveCount());

        assertTrue(state.undo());
        assertEquals(EquationPuzzleState.OP_NONE, state.getOpSlot(0));

        state.clearAllSlots();
        assertNull(state.getNumberSlotValue(0));
        assertFalse(state.canUndo());

        state.setTimerSeconds(15);
        state.reset();
        assertEquals(0, state.getTimerSeconds());
        assertEquals(0, state.getMoveCount());
    }

    @Test
    public void allConfiguredPuzzlesAreSolvableLeftToRight() {
        for (int p = 0; p < EquationPuzzleState.PUZZLES.length; p++) {
            EquationPuzzleState.Puzzle puzzle = EquationPuzzleState.PUZZLES[p];
            assertTrue("Puzzle " + p + " must have at least one valid left-to-right solution",
                    hasSolution(puzzle.numbers, puzzle.target));
        }
    }

    private boolean hasSolution(int[] nums, int target) {
        boolean[] used = new boolean[4];
        int[] perm = new int[4];
        return searchPerm(nums, used, perm, 0, target);
    }

    private boolean searchPerm(int[] nums, boolean[] used, int[] perm, int depth, int target) {
        if (depth == 4) {
            return searchOps(perm, target);
        }
        for (int i = 0; i < 4; i++) {
            if (!used[i]) {
                used[i] = true;
                perm[depth] = nums[i];
                if (searchPerm(nums, used, perm, depth + 1, target)) {
                    return true;
                }
                used[i] = false;
            }
        }
        return false;
    }

    private boolean searchOps(int[] perm, int target) {
        for (char op0 : EquationPuzzleState.ALLOWED_OPERATORS) {
            for (char op1 : EquationPuzzleState.ALLOWED_OPERATORS) {
                for (char op2 : EquationPuzzleState.ALLOWED_OPERATORS) {
                    Integer r0 = apply(perm[0], perm[1], op0);
                    if (r0 == null) continue;
                    Integer r1 = apply(r0, perm[2], op1);
                    if (r1 == null) continue;
                    Integer r2 = apply(r1, perm[3], op2);
                    if (r2 != null && r2 == target) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private Integer apply(int a, int b, char op) {
        switch (op) {
            case '+': return a + b;
            case '-': return a - b;
            case '*': return a * b;
            case '/': return (b != 0 && a % b == 0) ? (a / b) : null;
            default: return null;
        }
    }
}
