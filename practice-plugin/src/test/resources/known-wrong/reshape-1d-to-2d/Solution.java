package com.jinloes.practice;

public class Solution {
    public static int[][] reshape(int[] values, int rows, int cols) {
        if (values == null || rows <= 0 || cols <= 0) {
            throw new IllegalArgumentException("values must be non-null and rows, cols positive");
        }
        if (values.length != (long) rows * cols) {
            return new int[0][0];
        }
        // Wrong: fills column by column.
        int[][] grid = new int[rows][cols];
        for (int i = 0; i < values.length; i++) {
            grid[i % rows][i / rows] = values[i];
        }
        return grid;
    }
}
