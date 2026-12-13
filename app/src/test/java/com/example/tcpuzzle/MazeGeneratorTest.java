package com.example.tcpuzzle;

import org.junit.Test;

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
}
