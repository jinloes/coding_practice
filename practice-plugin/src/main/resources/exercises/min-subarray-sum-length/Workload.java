package com.jinloes.practice;

import java.util.Random;

/** Scaling workload for Minimum Length Subarray Sum: one call over size positive values. */
final class Workload {
    static final String UNIT = "call";
    static final int[] SIZES = {16384, 32768, 65536, 131072, 262144};

    private Workload() {}

    static Object prepare(int size) {
        Random random = new Random(size);
        int[] values = new int[size];
        for (int i = 0; i < size; i++) {
            values[i] = 1 + random.nextInt(1000);
        }
        return values;
    }

    static void run(Object state) {
        int[] values = (int[]) state;
        int result = Solution.minSubArrayLen(Integer.MAX_VALUE, values);
        if (result < 0) {
            throw new IllegalStateException("Unexpected result");
        }
    }

    static int units(int size) {
        return 1;
    }
}
