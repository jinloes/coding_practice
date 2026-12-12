package com.jinloes.practice;

public final class Solution {
    private Solution() {
    }

    public static int largestSquareArea(char[][] grid) {
        if (grid == null || grid.length == 0) {
            return 0;
        }
        if (grid[0] == null) {
            throw new IllegalArgumentException("Grid row must not be null");
        }
        int cols = grid[0].length;
        for (char[] row : grid) {
            if (row == null || row.length != cols) {
                throw new IllegalArgumentException("Grid must be rectangular with non-null rows");
            }
        }
        if (cols == 0) {
            return 0;
        }
        int[] dp = new int[cols + 1];
        int maxSide = 0;
        for (char[] row : grid) {
            int prevDiag = 0;
            for (int c = 1; c <= cols; c++) {
                int saved = dp[c];
                char cell = row[c - 1];
                if (cell == '1') {
                    dp[c] = 1 + Math.min(Math.min(dp[c], dp[c - 1]), prevDiag);
                    if (dp[c] > maxSide) {
                        maxSide = dp[c];
                    }
                } else if (cell == '0') {
                    dp[c] = 0;
                } else {
                    throw new IllegalArgumentException("Invalid grid cell: " + cell);
                }
                prevDiag = saved;
            }
        }
        return maxSide * maxSide;
    }
}
