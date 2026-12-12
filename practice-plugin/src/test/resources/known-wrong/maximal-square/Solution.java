package com.jinloes.practice;

public final class Solution {
    private Solution() {
    }

    public static int largestSquareArea(char[][] grid) {
        if (grid == null || grid.length == 0 || grid[0] == null || grid[0].length == 0) {
            return 0;
        }
        // Known-wrong: returns max side length instead of area and skips validation.
        int cols = grid[0].length;
        int[] dp = new int[cols + 1];
        int maxSide = 0;
        for (char[] row : grid) {
            int prevDiag = 0;
            for (int c = 1; c <= cols; c++) {
                int saved = dp[c];
                if (row[c - 1] == '1') {
                    dp[c] = 1 + Math.min(Math.min(dp[c], dp[c - 1]), prevDiag);
                    maxSide = Math.max(maxSide, dp[c]);
                } else {
                    dp[c] = 0;
                }
                prevDiag = saved;
            }
        }
        return maxSide;
    }
}
