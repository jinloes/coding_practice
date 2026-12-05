package com.jinloes.practice;

import java.util.Random;

/** Scaling workload for Reshape 1D Array to 2D: a fixed-width grid built from size values. */
final class Workload {
    static final String UNIT = "call";
    static final int[] SIZES = {16384, 32768, 65536, 131072, 262144};

    private Workload() {}

    static Object prepare(int size) {
        Random random = new Random(size);
        int[] values = new int[size];
        for (int i = 0; i < size; i++) {
            values[i] = random.nextInt();
        }
        return values;
    }

    static void run(Object state) {
        int[] values = (int[]) state;
        int[][] grid = Solution.reshape(values, values.length / 16, 16);
        if (grid.length != values.length / 16) {
            throw new IllegalStateException("Unexpected result");
        }
    }

    static int units(int size) {
        return 1;
    }
}
