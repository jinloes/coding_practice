package com.jinloes.practice;

import java.util.Arrays;
import java.util.Random;

/** Scaling workload for Sorted Squares on a sorted array of mixed-sign values. */
final class Workload {
    static final String UNIT = "call";
    static final int[] SIZES = {16384, 32768, 65536, 131072, 262144};

    private Workload() {}

    static Object prepare(int size) {
        Random random = new Random(size);
        int[] values = new int[size];
        for (int i = 0; i < size; i++) {
            values[i] = random.nextInt(2 * 46340 + 1) - 46340;
        }
        Arrays.sort(values);
        return values;
    }

    static void run(Object state) {
        int[] numbers = (int[]) state;
        if (Solution.sortedSquares(numbers).length != numbers.length) {
            throw new IllegalStateException("Unexpected result");
        }
    }

    static int units(int size) {
        return 1;
    }
}
