package com.jinloes.practice;

import java.util.Random;

/** Scaling workload for Maximum Average Subarray: one call over size values with a window of size / 4. */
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
        double result = Solution.maxAverage(values, Math.max(1, values.length / 4));
        if (Double.isNaN(result)) {
            throw new IllegalStateException("Unexpected result");
        }
    }

    static int units(int size) {
        return 1;
    }
}
