package com.jinloes.practice;

final class Workload {
    static final String UNIT = "call";
    static final int[] SIZES = {512, 1024, 2048, 4096, 8192};

    private Workload() {}

    static Object prepare(int size) {
        int cols = 16;
        int rows = size / cols;
        int[][] grid = new int[rows][cols];
        for (int r = 1; r < rows - 1; r += 3) {
            for (int c = 0; c < cols - 1; c++) {
                grid[r][c] = 1;
            }
        }
        return grid;
    }

    static void run(Object state) {
        int[][] grid = (int[][]) state;
        int result = Solution.shortestPath(grid, 1);
        if (result <= 0) {
            throw new IllegalStateException("bad path");
        }
    }

    static int units(int size) {
        return 1;
    }
}
