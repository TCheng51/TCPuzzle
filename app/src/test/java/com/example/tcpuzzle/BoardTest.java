package com.example.tcpuzzle;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for the extracted sliding board logic (Level 2).
 */
public class BoardTest {

    @Test
    public void initialStateHasNumbersOneToEight() {
        Board board = new Board();
        int[] tiles = board.getTiles();
        assertEquals(9, tiles.length);
        for (int i = 0; i < 8; i++) {
            assertEquals(i + 1, tiles[i]);
        }
        assertEquals(0, tiles[8]);
        assertEquals(8, board.getEmptyPos());
    }

    @Test
    public void freshBoardIsAlreadySolved() {
        assertTrue(new Board().isWon());
    }

    @Test
    public void moveOnlyAdjacentTilesAreAllowed() {
        Board board = new Board();
        assertFalse(board.move(0)); // not adjacent to the empty tile at position 8
        assertTrue(board.move(7)); // adjacent horizontally
        assertEquals(7, board.getEmptyPos());
    }

    @Test
    public void shuffleBreaksSolvedState() {
        Board board = new Board();
        assertTrue(board.isWon());
        board.shuffle();
        int[] tiles = board.getTiles();
        assertFalse(board.isWon());
        boolean hasEight = false;
        for (int t : tiles) {
            if (t == 8) {
                hasEight = true;
            }
        }
        assertTrue(hasEight);
    }

    /**
     * Bug 8: shuffle should never leave the board in a solved state.
     * Even though the inversion count check makes the shuffle solvable,
     * there's an extremely small chance it could land back in solved state.
     * This test runs many iterations to catch that edge case.
     */
    @Test
    public void shuffleNeverLeavesBoardSolved() {
        for (int i = 0; i < 1000; i++) {
            Board board = new Board();
            board.shuffle();
            assertFalse("shuffle() should never leave board solved (iteration " + i + ")",
                board.isWon());
        }
    }
}
