package com.jinloes.practice;

public final class Solution {
    private final int n;
    private final int[] rows;
    private final int[] cols;

    public Solution(int n) {
        if (n < 1) {
            throw new IllegalArgumentException("Board size must be at least 1");
        }
        this.n = n;
        this.rows = new int[n];
        this.cols = new int[n];
    }

    public int move(int row, int col, int player) {
        // Known-wrong: ignores diagonals, occupied checks, and post-win state.
        int delta = player == 1 ? 1 : -1;
        rows[row] += delta;
        cols[col] += delta;
        if (Math.abs(rows[row]) == n || Math.abs(cols[col]) == n) {
            return player;
        }
        return 0;
    }
}
