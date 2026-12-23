package com.example.tcpuzzle;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Queue;
import java.util.Random;

/** Generates the 8x8 maze walls for the maze level (Level 3). */
public class MazeGenerator {

    public static final int GRID_SIZE = 8;
    public static final int START_POS = 56; // Bottom-left (7,0)
    public static final int END_POS = 7;   // Top-right (0,7)
    public static final int GRID_CELLS = GRID_SIZE * GRID_SIZE;
    private static final int MAX_GENERATION_ATTEMPTS = 20;

    public static boolean[] generateMaze() {
        for (int attempt = 0; attempt < MAX_GENERATION_ATTEMPTS; attempt++) {
            boolean[] walls = createMazeCandidate();
            if (isSolvable(walls)) {
                return walls;
            }
        }
        boolean[] fallback = createMazeCandidate();
        ensurePath(fallback);
        return fallback;
    }

    private static boolean[] createMazeCandidate() {
        boolean[] walls = new boolean[GRID_CELLS];
        for (int i = 0; i < GRID_CELLS; i++) {
            walls[i] = true;
        }

        // Perfect maze via recursive backtracker (DFS).
        // Rooms are cells where both row and col are odd; cells between two rooms
        // (exactly one coordinate odd) are corridors and are carved as connections.
        // Everything else stays a wall, which guarantees a proper maze with dead ends.
        int startRoom = 1 * GRID_SIZE + 1; // (1,1)
        boolean[] visited = new boolean[GRID_CELLS];
        dfsMaze(startRoom, visited, walls);

        walls[START_POS] = false;
        walls[END_POS] = false;

        // Add some random holes to make it slightly less restrictive than a perfect maze
        Random random = new Random();
        for (int i = 0; i < GRID_CELLS; i++) {
            if (walls[i] && random.nextFloat() < 0.15f) {
                walls[i] = false;
            }
        }

        return walls;
    }

    /** Returns true if a walkable orthogonal path exists from START_POS to END_POS. */
    public static boolean isSolvable(boolean[] walls) {
        return isSolvable(walls, START_POS, END_POS);
    }

    /** Returns true if a walkable orthogonal path exists from startPos to endPos. */
    public static boolean isSolvable(boolean[] walls, int startPos, int endPos) {
        if (walls == null || walls.length != GRID_CELLS) {
            return false;
        }
        if (startPos < 0 || startPos >= GRID_CELLS || endPos < 0 || endPos >= GRID_CELLS) {
            return false;
        }
        if (walls[startPos] || walls[endPos]) {
            return false;
        }
        if (startPos == endPos) {
            return true;
        }

        boolean[] visited = new boolean[GRID_CELLS];
        Queue<Integer> queue = new ArrayDeque<>();
        visited[startPos] = true;
        queue.add(startPos);

        int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        while (!queue.isEmpty()) {
            Integer currentObj = queue.poll();
            if (currentObj == null) {
                continue;
            }
            int current = currentObj;
            int row = current / GRID_SIZE;
            int col = current % GRID_SIZE;

            for (int[] dir : directions) {
                int nextRow = row + dir[0];
                int nextCol = col + dir[1];
                if (nextRow < 0 || nextRow >= GRID_SIZE || nextCol < 0 || nextCol >= GRID_SIZE) {
                    continue;
                }
                int next = nextRow * GRID_SIZE + nextCol;
                if (visited[next] || walls[next]) {
                    continue;
                }
                if (next == endPos) {
                    return true;
                }
                visited[next] = true;
                queue.add(next);
            }
        }
        return false;
    }

    private static void ensurePath(boolean[] walls) {
        int row = START_POS / GRID_SIZE;
        int col = START_POS % GRID_SIZE;
        int targetRow = END_POS / GRID_SIZE;
        int targetCol = END_POS % GRID_SIZE;

        walls[START_POS] = false;
        while (col != targetCol) {
            col += col < targetCol ? 1 : -1;
            walls[row * GRID_SIZE + col] = false;
        }
        while (row != targetRow) {
            row += row < targetRow ? 1 : -1;
            walls[row * GRID_SIZE + col] = false;
        }
    }

    private static void dfsMaze(int room, boolean[] visited, boolean[] walls) {
        visited[room] = true;
        walls[room] = false;

        // Neighboring rooms are two cells away in each direction
        int[][] directions = {{-2, 0}, {2, 0}, {0, -2}, {0, 2}};
        List<int[]> order = new ArrayList<>();
        for (int[] dir : directions) {
            order.add(dir);
        }
        Collections.shuffle(order);

        for (int[] dir : order) {
            int nextRow = room / GRID_SIZE + dir[0];
            int nextCol = room % GRID_SIZE + dir[1];
            if (nextRow < 0 || nextRow >= GRID_SIZE || nextCol < 0 || nextCol >= GRID_SIZE) continue;

            int next = nextRow * GRID_SIZE + nextCol;
            if (visited[next]) continue;

            // Knock down the corridor cell between this room and the next room
            walls[(room / GRID_SIZE + nextRow) / 2 * GRID_SIZE + (room % GRID_SIZE + nextCol) / 2] = false;
            dfsMaze(next, visited, walls);
        }
    }
}
