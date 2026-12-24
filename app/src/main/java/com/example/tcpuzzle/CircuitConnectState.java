package com.example.tcpuzzle;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Queue;
import java.util.Random;

/**
 * State holder and BFS connectivity validator for Level 5: Circuit Connect.
 * Uses a 4-bit direction mask (Up=1, Right=2, Down=4, Left=8).
 */
public class CircuitConnectState {

    public static final int GRID_SIZE = 4;
    public static final int CELL_COUNT = GRID_SIZE * GRID_SIZE;

    public static final int UP = 1;     // 0b0001
    public static final int RIGHT = 2;  // 0b0010
    public static final int DOWN = 4;   // 0b0100
    public static final int LEFT = 8;   // 0b1000

    public enum TileType {
        STRAIGHT,
        CORNER,
        T_JUNCTION,
        CROSS
    }

    public static final int SOURCE_INDEX = 0; // (0, 0)
    public static final int[] SINK_INDICES = {3, 15}; // (0, 3) and (3, 3)

    /**
     * Pre-verified solved 4x4 circuit layout with zero dangling ends.
     * Includes Source, 2 Sinks, Straight, Corner, T-junction, and Cross tiles.
     *
     * Row 0: [S: R,D ] - [—: L,R ] - [┬: L,R,D] - [B1: L  ]
     * Row 1: [│: U,D ]   [┌: R,D ] - [┼: ALL  ] - [┐: L,D]
     * Row 2: [├: U,R,D]- [┴: U,L,R]- [┤: U,D,L]   [│: U,D]
     * Row 3: [└: U,R ] - [—: L,R ] - [┴: U,L,R] - [B2: U,L]
     */
    public static final int[] SOLVED_MASKS = {
            RIGHT | DOWN,                   // (0,0) Source
            LEFT | RIGHT,                   // (0,1) Straight
            LEFT | RIGHT | DOWN,            // (0,2) T-junction
            LEFT,                           // (0,3) Sink 1

            UP | DOWN,                      // (1,0) Straight
            RIGHT | DOWN,                   // (1,1) Corner
            UP | RIGHT | DOWN | LEFT,       // (1,2) Cross
            LEFT | DOWN,                    // (1,3) Corner

            UP | RIGHT | DOWN,              // (2,0) T-junction
            UP | LEFT | RIGHT,              // (2,1) T-junction
            UP | DOWN | LEFT,               // (2,2) T-junction
            UP | DOWN,                      // (2,3) Straight

            UP | RIGHT,                     // (3,0) Corner
            LEFT | RIGHT,                   // (3,1) Straight
            UP | LEFT | RIGHT,              // (3,2) T-junction
            UP | LEFT                       // (3,3) Sink 2
    };

    private static final int[] DR = {-1, 0, 1, 0};
    private static final int[] DC = {0, 1, 0, -1};
    private static final int[] DIR_MASK = {UP, RIGHT, DOWN, LEFT};
    private static final int[] OPP_MASK = {DOWN, LEFT, UP, RIGHT};

    private final int[] masks = new int[CELL_COUNT];
    private final boolean[] energized = new boolean[CELL_COUNT];
    private final Random random;

    private int timerSeconds = 0;
    private int moveCount = 0;
    private boolean isCompleted = false;
    private Runnable onLevelComplete;

    public CircuitConnectState() {
        this(new Random());
    }

    public CircuitConnectState(Random random) {
        this.random = random;
        reset();
    }

    public void setOnLevelComplete(Runnable onLevelComplete) {
        this.onLevelComplete = onLevelComplete;
    }

    public int getMask(int index) {
        return masks[index];
    }

    public int[] getMasks() {
        return Arrays.copyOf(masks, masks.length);
    }

    public boolean isEnergized(int index) {
        return energized[index];
    }

    public boolean isSource(int index) {
        return index == SOURCE_INDEX;
    }

    public boolean isSink(int index) {
        for (int sink : SINK_INDICES) {
            if (index == sink) {
                return true;
            }
        }
        return false;
    }

    public boolean isFixed(int index) {
        return isSource(index) || isSink(index);
    }

    public int getTimerSeconds() {
        return timerSeconds;
    }

    public void setTimerSeconds(int timerSeconds) {
        this.timerSeconds = Math.max(0, timerSeconds);
    }

    public void incrementTimer() {
        if (!isCompleted) {
            timerSeconds++;
        }
    }

    public int getMoveCount() {
        return moveCount;
    }

    public boolean isCompleted() {
        return isCompleted;
    }

    public int getPoweredSinkCount() {
        int count = 0;
        for (int sink : SINK_INDICES) {
            if (energized[sink]) {
                count++;
            }
        }
        return count;
    }

    public int getTotalSinkCount() {
        return SINK_INDICES.length;
    }

    /**
     * Rotates a 4-bit direction mask 90 degrees clockwise.
     * UP(1) -> RIGHT(2) -> DOWN(4) -> LEFT(8) -> UP(1).
     */
    public static int rotateClockwise(int mask) {
        int m = mask & 0xF;
        return ((m << 1) & 0xF) | ((m >> 3) & 1);
    }

    public static TileType getTileType(int mask) {
        int bits = Integer.bitCount(mask & 0xF);
        if (bits == 4) {
            return TileType.CROSS;
        }
        if (bits == 3) {
            return TileType.T_JUNCTION;
        }
        if (bits == 2) {
            int m = mask & 0xF;
            if (m == (UP | DOWN) || m == (LEFT | RIGHT)) {
                return TileType.STRAIGHT;
            }
            return TileType.CORNER;
        }
        return TileType.CORNER;
    }

    /**
     * Taps the tile at the given index, rotating it 90 degrees clockwise if rotatable.
     * Runs BFS to recompute energized tiles and checks completion.
     *
     * @return true if the tile was rotated, false if fixed or level already completed.
     */
    public boolean rotateTile(int index) {
        if (isCompleted || index < 0 || index >= CELL_COUNT || isFixed(index)) {
            return false;
        }
        masks[index] = rotateClockwise(masks[index]);
        moveCount++;
        recalculatePower();
        if (checkWin()) {
            isCompleted = true;
            if (onLevelComplete != null) {
                onLevelComplete.run();
            }
        }
        return true;
    }

    /**
     * Resets the board from the verified solved layout and applies random rotations.
     * Guarantees the puzzle is not already solved at the start.
     */
    public void reset() {
        timerSeconds = 0;
        moveCount = 0;
        isCompleted = false;

        for (int attempt = 0; attempt < 20; attempt++) {
            for (int i = 0; i < CELL_COUNT; i++) {
                int mask = SOLVED_MASKS[i];
                if (!isFixed(i)) {
                    int turns = random.nextInt(4);
                    for (int t = 0; t < turns; t++) {
                        mask = rotateClockwise(mask);
                    }
                }
                masks[i] = mask;
            }
            recalculatePower();
            if (!checkWin()) {
                return;
            }
        }

        // Deterministic fallback scramble if random attempts somehow stayed solved.
        for (int i = 0; i < CELL_COUNT; i++) {
            masks[i] = isFixed(i) ? SOLVED_MASKS[i] : rotateClockwise(SOLVED_MASKS[i]);
        }
        recalculatePower();
    }

    /**
     * Restores a previously saved state.
     */
    public void restoreState(int[] savedMasks, int savedMoves, int savedTimerSeconds) {
        if (savedMasks == null || savedMasks.length != CELL_COUNT) {
            reset();
            return;
        }
        System.arraycopy(savedMasks, 0, masks, 0, CELL_COUNT);
        this.moveCount = Math.max(0, savedMoves);
        this.timerSeconds = Math.max(0, savedTimerSeconds);
        recalculatePower();
        this.isCompleted = checkWin();
    }

    /**
     * Sets explicit masks (useful for unit tests).
     */
    public void setMasks(int[] newMasks) {
        if (newMasks == null || newMasks.length != CELL_COUNT) {
            throw new IllegalArgumentException("Expected " + CELL_COUNT + " masks");
        }
        System.arraycopy(newMasks, 0, masks, 0, CELL_COUNT);
        recalculatePower();
        isCompleted = checkWin();
    }

    /**
     * Runs BFS starting from SOURCE_INDEX. Electricity conducts between adjacent
     * tiles only when both tiles have matching opposite open ends.
     */
    public void recalculatePower() {
        Arrays.fill(energized, false);
        Queue<Integer> queue = new ArrayDeque<>();
        energized[SOURCE_INDEX] = true;
        queue.add(SOURCE_INDEX);

        while (!queue.isEmpty()) {
            Integer polled = queue.poll();
            if (polled == null) {
                continue;
            }
            int curr = polled;
            int currMask = masks[curr];
            int row = curr / GRID_SIZE;
            int col = curr % GRID_SIZE;

            for (int d = 0; d < 4; d++) {
                if ((currMask & DIR_MASK[d]) == 0) {
                    continue;
                }
                int nr = row + DR[d];
                int nc = col + DC[d];
                if (nr < 0 || nr >= GRID_SIZE || nc < 0 || nc >= GRID_SIZE) {
                    continue;
                }
                int next = nr * GRID_SIZE + nc;
                if (energized[next]) {
                    continue;
                }
                if ((masks[next] & OPP_MASK[d]) != 0) {
                    energized[next] = true;
                    queue.add(next);
                }
            }
        }
    }

    public boolean checkWin() {
        for (int sink : SINK_INDICES) {
            if (!energized[sink]) {
                return false;
            }
        }
        return true;
    }
}
