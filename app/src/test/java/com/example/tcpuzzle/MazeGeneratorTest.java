package com.example.tcpuzzle;

import org.junit.Test;

import java.util.Arrays;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for the maze generator (Level 3).
 */
public class MazeGeneratorTest {

    @Test
    public void mazeHasStartAndEndOpen() {
        boolean[] walls = MazeGenerator.generateMaze();
        assertEquals(64, walls.length);
        assertFalse(walls[MazeGenerator.START_POS]);
        assertFalse(walls[MazeGenerator.END_POS]);
    }

    @Test
    public void mazeHasOpenCells() {
        boolean[] walls = MazeGenerator.generateMaze();
        int openCount = 0;
        for (boolean w : walls) {
            if (!w) {
                openCount++;
            }
        }
        // A generated maze should have plenty of open (walkable) cells.
        assertTrue("Expected open cells in maze", openCount > 20);
    }

    @Test
    public void generatedMazesAreAlwaysSolvable() {
        for (int i = 0; i < 200; i++) {
            boolean[] walls = MazeGenerator.generateMaze();
            assertFalse("Start should be open on iteration " + i, walls[MazeGenerator.START_POS]);
            assertFalse("End should be open on iteration " + i, walls[MazeGenerator.END_POS]);
            assertTrue("Generated maze should be solvable on iteration " + i,
                    MazeGenerator.isSolvable(walls));
        }
    }

    @Test
    public void isSolvableDetectsBlockedMazeAndTrappedStart() {
        boolean[] allWalls = new boolean[MazeGenerator.GRID_CELLS];
        Arrays.fill(allWalls, true);
        assertFalse(MazeGenerator.isSolvable(allWalls));

        // Open start and end, but keep all neighbors walled off.
        allWalls[MazeGenerator.START_POS] = false;
        allWalls[MazeGenerator.END_POS] = false;
        assertFalse(MazeGenerator.isSolvable(allWalls));

        // Simulate a trapped player at (0,0) even though start->end is open.
        boolean[] validMaze = MazeGenerator.generateMaze();
        validMaze[0] = false;
        validMaze[1] = true;
        validMaze[MazeGenerator.GRID_SIZE] = true;
        assertFalse(MazeGenerator.isSolvable(validMaze, 0, MazeGenerator.END_POS));
    }

    @Test
    public void isSolvableRejectsInvalidInputs() {
        assertFalse(MazeGenerator.isSolvable(null));
        assertFalse(MazeGenerator.isSolvable(new boolean[10]));
        boolean[] openMaze = new boolean[MazeGenerator.GRID_CELLS];
        assertFalse(MazeGenerator.isSolvable(openMaze, -1, MazeGenerator.END_POS));
        assertFalse(MazeGenerator.isSolvable(openMaze, MazeGenerator.START_POS, MazeGenerator.GRID_CELLS));
    }
}
