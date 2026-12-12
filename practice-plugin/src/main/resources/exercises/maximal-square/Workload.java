package com.jinloes.practice;

final class Workload {
    static final String UNIT = "grid";
    static final int[] SIZES = {4096, 8192, 16384, 32768, 65536};

    private Workload() {
    }

    static Object prepare(int size) {
        int rows = 16;
        int cols = size / rows;
        char[][] grid = new char[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                grid[r][c] = ((r + c) % 17 == 0) ? '0' : '1';
            }
        }
        return grid;
    }

    static void run(Object state) {
        int area = Solution.largestSquareArea((char[][]) state);
        if (area <= 0) {
            throw new IllegalStateException("Expected positive area");
        }
    }

    static int units(int size) {
        return 1;
    }
}
