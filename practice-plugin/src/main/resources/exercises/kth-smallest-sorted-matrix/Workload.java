package com.jinloes.practice;

final class Workload {
    static final String UNIT = "call";
    static final int[] SIZES = {100, 200, 400, 800};

    private Workload() {
    }

    private record State(int[][] matrix, int k, int expected) {
    }

    static Object prepare(int size) {
        int[][] matrix = new int[size][size];
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                matrix[r][c] = r * 3 + c * 5;
            }
        }
        int k = size * size / 2;
        int[] counts = new int[size * 3 + size * 5 + 1];
        for (int[] row : matrix) {
            for (int value : row) {
                counts[value]++;
            }
        }
        int seen = 0;
        int expected = 0;
        for (int v = 0; v < counts.length; v++) {
            seen += counts[v];
            if (seen >= k) {
                expected = v;
                break;
            }
        }
        return new State(matrix, k, expected);
    }

    static void run(Object state) {
        State input = (State) state;
        int actual = new Solution().kthSmallest(input.matrix(), input.k());
        if (actual != input.expected()) {
            throw new IllegalStateException("expected " + input.expected() + " but got " + actual);
        }
    }

    static int units(int size) {
        return 1;
    }
}
