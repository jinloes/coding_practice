package com.jinloes.practice;

import java.util.HashSet;
import java.util.Set;

public final class Solution {
    private final int n;
    private final int[] rows;
    private final int[] cols;
    private int diag;
    private int antiDiag;
    private int winner;
    private final Set<Long> occupied = new HashSet<>();

    public Solution(int n) {
        if (n < 1) {
            throw new IllegalArgumentException("Board size must be at least 1");
        }
        this.n = n;
        this.rows = new int[n];
        this.cols = new int[n];
    }

    public int move(int row, int col, int player) {
        if (winner != 0) {
            throw new IllegalStateException("Game already won by player " + winner);
        }
        if (row < 0 || row >= n || col < 0 || col >= n) {
            throw new IllegalArgumentException("Move out of bounds: (" + row + ", " + col + ")");
        }
        if (player != 1 && player != 2) {
            throw new IllegalArgumentException("Player must be 1 or 2");
        }
        long key = (((long) row) << 32) | (col & 0xFFFFFFFFL);
        if (!occupied.add(key)) {
            throw new IllegalArgumentException("Cell already occupied: (" + row + ", " + col + ")");
        }
        int delta = player == 1 ? 1 : -1;
        rows[row] += delta;
        cols[col] += delta;
        if (row == col) {
            diag += delta;
        }
        if (row + col == n - 1) {
            antiDiag += delta;
        }
        if (Math.abs(rows[row]) == n
                || Math.abs(cols[col]) == n
                || Math.abs(diag) == n
                || Math.abs(antiDiag) == n) {
            winner = player;
            return player;
        }
        return 0;
    }
}
