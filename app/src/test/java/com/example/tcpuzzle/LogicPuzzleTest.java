package com.example.tcpuzzle;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;

/**
 * Unit tests for LogicPuzzle to ensure puzzle difficulty.
 * Bug 4: solutionResIds should not match itemResIds order exactly,
 * otherwise the puzzle is trivial.
 */
public class LogicPuzzleTest {

    @Test
    public void puzzle1_solutionOrderDiffersFromItemOrder() {
        LogicPuzzle.Puzzle puzzle = LogicPuzzle.getPuzzle(0);

        // Solution order should NOT be identical to item order
        // If they match exactly, user can solve without reading clues
        boolean[] match = new boolean[puzzle.itemResIds.length];
        for (int i = 0; i < puzzle.itemResIds.length; i++) {
            if (puzzle.itemResIds[i] == puzzle.solutionResIds[i]) {
                match[i] = true;
            }
        }

        // At least one position should differ
        boolean hasDifference = false;
        for (boolean m : match) {
            if (!m) {
                hasDifference = true;
                break;
            }
        }

        assertFalse("Puzzle 1 solution order should differ from item order to require reasoning",
            !hasDifference);
    }

    @Test
    public void puzzle2_solutionOrderDiffersFromItemOrder() {
        LogicPuzzle.Puzzle puzzle = LogicPuzzle.getPuzzle(1);

        // Solution order should NOT be identical to item order
        boolean[] match = new boolean[puzzle.itemResIds.length];
        for (int i = 0; i < puzzle.itemResIds.length; i++) {
            if (puzzle.itemResIds[i] == puzzle.solutionResIds[i]) {
                match[i] = true;
            }
        }

        // At least one position should differ
        boolean hasDifference = false;
        for (boolean m : match) {
            if (!m) {
                hasDifference = true;
                break;
            }
        }

        assertFalse("Puzzle 2 solution order should differ from item order to require reasoning",
            !hasDifference);
    }

    @Test
    public void randomPuzzle_returnsValidPuzzle() {
        LogicPuzzle.Puzzle puzzle = LogicPuzzle.randomPuzzle();

        // Should return a valid puzzle with all fields populated
        assertFalse("Puzzle should have a story", puzzle.storyRes == 0);
        assertFalse("Puzzle should have 4 clues", puzzle.clueResIds.length != 4);
        assertFalse("Puzzle should have 4 items", puzzle.itemResIds.length != 4);
        assertFalse("Puzzle should have 4 solution items", puzzle.solutionResIds.length != 4);
    }

    @org.junit.Test
    public void puzzles_solutionsMatchClues() {
        LogicPuzzle.Puzzle p1 = LogicPuzzle.getPuzzle(0);
        org.junit.Assert.assertArrayEquals(
                new int[]{R.string.bike, R.string.doll, R.string.robot, R.string.console},
                p1.solutionResIds
        );

        LogicPuzzle.Puzzle p2 = LogicPuzzle.getPuzzle(1);
        org.junit.Assert.assertArrayEquals(
                new int[]{R.string.salad, R.string.pizza, R.string.sushi, R.string.taco},
                p2.solutionResIds
        );
    }
}