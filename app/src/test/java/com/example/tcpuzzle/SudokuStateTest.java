package com.example.tcpuzzle;

import org.junit.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class SudokuStateTest {

    @Test
    public void initialPuzzleHasUniqueSolutionAndSevenClues() {
        int clueCount = 0;
        for (int v : SudokuState.INITIAL_CLUES) {
            if (v != 0) clueCount++;
        }
        assertEquals(7, clueCount);
        assertEquals("Pre-seeded puzzle must have exactly 1 solution",
                1, SudokuState.countSolutions(SudokuState.INITIAL_CLUES, 2));

        SudokuState state = new SudokuState();
        state.setBoardForTest(SudokuState.SOLUTION);
        assertTrue(state.isCompleted());
        assertEquals(0, state.getConflictCount());
    }

    @Test
    public void lockedCluesCannotBeSelectedOrEdited() {
        SudokuState state = new SudokuState();
        assertTrue(state.isLocked(0)); // value 1
        assertFalse(state.selectCell(0));
        assertEquals(-1, state.getSelectedCell());
        assertFalse(state.setSelectedValue(2));
        assertEquals(1, state.getValue(0));
    }

    @Test
    public void selectionHighlightsRowColAndBox() {
        SudokuState state = new SudokuState();
        assertTrue(state.selectCell(1)); // row 0, col 1, box (0,0)
        assertTrue(state.isHighlightedWithSelection(0));  // same row & box
        assertTrue(state.isHighlightedWithSelection(3));  // same row
        assertTrue(state.isHighlightedWithSelection(5));  // same col & box
        assertTrue(state.isHighlightedWithSelection(4));  // same box
        assertTrue(state.isHighlightedWithSelection(13)); // same col
        assertFalse(state.isHighlightedWithSelection(10)); // row 2, col 2 (unrelated)
    }

    @Test
    public void conflictsFlagRowColumnAndBoxDuplicates() {
        SudokuState state = new SudokuState();
        // Cell (0,1) is empty; putting 1 conflicts with locked (0,0)=1 (row & box) and (1,2)=1 (box? no row 1 col 2)
        assertTrue(state.selectCell(1));
        assertTrue(state.setSelectedValue(1));
        assertTrue(state.hasConflict(1));
        assertTrue(state.hasConflict(0));
        assertTrue(state.getConflictCount() >= 2);
        assertFalse(state.isCompleted());

        // Erase resolves conflict
        assertTrue(state.eraseSelected());
        assertEquals(0, state.getConflictCount());
    }

    @Test
    public void completingFinalCellTriggersCallbackOnce() {
        SudokuState state = new SudokuState();
        AtomicInteger calls = new AtomicInteger(0);
        state.setOnLevelComplete(calls::incrementAndGet);

        int[] almostDone = SudokuState.SOLUTION.clone();
        almostDone[15] = 0; // (3,3) is editable
        state.setBoardForTest(almostDone);
        assertFalse(state.isCompleted());

        assertTrue(state.selectCell(15));
        assertTrue(state.setSelectedValue(SudokuState.SOLUTION[15]));
        assertTrue(state.isCompleted());
        assertEquals(1, calls.get());
        assertEquals(0, state.getConflictCount());
    }
}
