package com.example.tcpuzzle;

import org.junit.Test;

import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class CircuitConnectStateTest {

    @Test
    public void rotateClockwiseCyclesAllFourDirections() {
        assertEquals(CircuitConnectState.RIGHT, CircuitConnectState.rotateClockwise(CircuitConnectState.UP));
        assertEquals(CircuitConnectState.DOWN, CircuitConnectState.rotateClockwise(CircuitConnectState.RIGHT));
        assertEquals(CircuitConnectState.LEFT, CircuitConnectState.rotateClockwise(CircuitConnectState.DOWN));
        assertEquals(CircuitConnectState.UP, CircuitConnectState.rotateClockwise(CircuitConnectState.LEFT));

        // Full 360 rotation returns original mask
        int corner = CircuitConnectState.UP | CircuitConnectState.RIGHT;
        int m = corner;
        for (int i = 0; i < 4; i++) {
            m = CircuitConnectState.rotateClockwise(m);
        }
        assertEquals(corner, m);
    }

    @Test
    public void solvedLayoutPowersAllSinksAndHasNoDanglingEnds() {
        CircuitConnectState state = new CircuitConnectState(new Random(42));
        state.setMasks(CircuitConnectState.SOLVED_MASKS);

        assertTrue("Solved layout should satisfy win condition", state.checkWin());
        assertEquals(state.getTotalSinkCount(), state.getPoweredSinkCount());

        int[] dr = {-1, 0, 1, 0};
        int[] dc = {0, 1, 0, -1};
        int[] dir = {CircuitConnectState.UP, CircuitConnectState.RIGHT, CircuitConnectState.DOWN, CircuitConnectState.LEFT};
        int[] opp = {CircuitConnectState.DOWN, CircuitConnectState.LEFT, CircuitConnectState.UP, CircuitConnectState.RIGHT};

        for (int i = 0; i < CircuitConnectState.CELL_COUNT; i++) {
            assertTrue("All tiles in solved layout should be energized: " + i, state.isEnergized(i));
            int r = i / 4;
            int c = i % 4;
            int mask = CircuitConnectState.SOLVED_MASKS[i];
            for (int d = 0; d < 4; d++) {
                if ((mask & dir[d]) != 0) {
                    int nr = r + dr[d];
                    int nc = c + dc[d];
                    assertTrue("No open edge should point outside grid at cell " + i,
                            nr >= 0 && nr < 4 && nc >= 0 && nc < 4);
                    int neighborMask = CircuitConnectState.SOLVED_MASKS[nr * 4 + nc];
                    assertTrue("Neighbor should have matching opposite open end for cell " + i,
                            (neighborMask & opp[d]) != 0);
                }
            }
        }
    }

    @Test
    public void solvedLayoutContainsAllFourTileTypes() {
        boolean hasStraight = false;
        boolean hasCorner = false;
        boolean hasT = false;
        boolean hasCross = false;

        for (int i = 0; i < CircuitConnectState.CELL_COUNT; i++) {
            if (i == CircuitConnectState.SOURCE_INDEX || i == 3 || i == 15) {
                continue;
            }
            CircuitConnectState.TileType type = CircuitConnectState.getTileType(CircuitConnectState.SOLVED_MASKS[i]);
            if (type == CircuitConnectState.TileType.STRAIGHT) hasStraight = true;
            if (type == CircuitConnectState.TileType.CORNER) hasCorner = true;
            if (type == CircuitConnectState.TileType.T_JUNCTION) hasT = true;
            if (type == CircuitConnectState.TileType.CROSS) hasCross = true;
        }
        assertTrue(hasStraight);
        assertTrue(hasCorner);
        assertTrue(hasT);
        assertTrue(hasCross);
    }

    @Test
    public void resetProducesUnsolvedBoardAndFixedTilesCannotRotate() {
        CircuitConnectState state = new CircuitConnectState(new Random(7));
        assertFalse("Fresh board should not already be solved", state.isCompleted());
        assertFalse(state.checkWin());
        assertEquals(0, state.getMoveCount());

        int sourceMaskBefore = state.getMask(CircuitConnectState.SOURCE_INDEX);
        assertFalse(state.rotateTile(CircuitConnectState.SOURCE_INDEX));
        assertEquals(sourceMaskBefore, state.getMask(CircuitConnectState.SOURCE_INDEX));
        assertEquals(0, state.getMoveCount());
    }

    @Test
    public void rotatingFinalTileTriggersWinCallbackOnce() {
        CircuitConnectState state = new CircuitConnectState(new Random(1));
        AtomicInteger callbackCount = new AtomicInteger(0);
        state.setOnLevelComplete(callbackCount::incrementAndGet);

        int[] almostSolved = CircuitConnectState.SOLVED_MASKS.clone();
        // Rotate (0,2) T-junction (L|R|D) by 90 degrees -> (U|L|D), disconnecting RIGHT from Sink 1.
        almostSolved[2] = CircuitConnectState.rotateClockwise(CircuitConnectState.SOLVED_MASKS[2]);
        state.setMasks(almostSolved);
        assertFalse("Sink 1 should be disconnected before rotating tile 2 back", state.isCompleted());

        // Rotating once: (U|L|D) -> (U|R|D), which reconnects RIGHT to Sink 1 via the powered lower branch (DOWN).
        assertTrue(state.rotateTile(2));
        assertTrue(state.isCompleted());
        assertEquals(1, callbackCount.get());
        assertEquals(1, state.getMoveCount());

        // Further taps after completion are ignored.
        assertFalse(state.rotateTile(1));
        assertEquals(1, callbackCount.get());
    }
}
