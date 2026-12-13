package com.example.tcpuzzle;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** State holder for the 3x3 sliding number puzzle (Level 2). */
public class Board {

    public static final int SIZE = 3;
    public static final int TILE_COUNT = 9;

    private final int[] tiles = new int[TILE_COUNT];
    private int emptyPos;

    public Board() {
        reset();
    }

    public void reset() {
        for (int i = 0; i < 8; i++) {
            tiles[i] = i + 1;
        }
        tiles[8] = 0; // 0 represents the empty space
        emptyPos = 8;
    }

    public int[] getTiles() {
        return tiles.clone();
    }

    public int getEmptyPos() {
        return emptyPos;
    }

    public int getTile(int pos) {
        return tiles[pos];
    }

    public boolean move(int pos) {
        if (!isAdjacent(pos, emptyPos)) {
            return false;
        }
        swap(pos, emptyPos);
        emptyPos = pos;
        return true;
    }

    private boolean isAdjacent(int p1, int p2) {
        int r1 = p1 / SIZE, c1 = p1 % SIZE;
        int r2 = p2 / SIZE, c2 = p2 % SIZE;
        return (Math.abs(r1 - r2) == 1 && c1 == c2) || (Math.abs(c1 - c2) == 1 && r1 == r2);
    }

    private void swap(int p1, int p2) {
        int temp = tiles[p1];
        tiles[p1] = tiles[p2];
        tiles[p2] = temp;
    }

    public boolean isWon() {
        for (int i = 0; i < 8; i++) {
            if (tiles[i] != i + 1) {
                return false;
            }
        }
        return true;
    }

    public void setState(int[] tiles, int emptyPos) {
        System.arraycopy(tiles, 0, this.tiles, 0, tiles.length);
        this.emptyPos = emptyPos;
    }

    public void shuffle() {
        List<Integer> list = new ArrayList<>();
        for (int i = 1; i <= 8; i++) {
            list.add(i);
        }
        Collections.shuffle(list);
        // Guarantee solvability: on a 3x3 board with the empty tile fixed at the
        // bottom-right, a board is solvable iff the inversion count is even.
        int inversions = 0;
        for (int i = 0; i < list.size(); i++) {
            for (int j = i + 1; j < list.size(); j++) {
                if (list.get(i) > list.get(j)) {
                    inversions++;
                }
            }
        }
        if (inversions % 2 != 0) {
            Collections.swap(list, 0, 1);
        }
        for (int i = 0; i < 8; i++) {
            tiles[i] = list.get(i);
        }
        tiles[8] = 0;
        emptyPos = 8;

        // Bug 8: Even with inversion check, there's a tiny chance shuffle lands on solved state.
        // If solved, swap two non-empty tiles to break it.
        if (isWon()) {
            swap(0, 1);
        }
    }
}
