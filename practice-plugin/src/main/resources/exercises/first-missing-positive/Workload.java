package com.jinloes.practice;

import java.util.Random;

/** Scaling workload for First Missing Positive; the input is cloned per run because solutions may modify it. */
final class Workload {
    static final String UNIT = "call";
    static final int[] SIZES = {8192, 16384, 32768, 65536, 131072};

    private Workload() {}

    static Object prepare(int size) {
        int[] values = new int[size];
        for (int i = 0; i < size; i++) {
            values[i] = size - i;
        }
        values[size / 2] = -1;
        return values;
    }

    static void run(Object state) {
        int[] copy = (int[]) state;
        int answer = Solution.firstMissingPositive(copy);
        if (answer < 1 || answer > copy.length + 1) {
            throw new IllegalStateException("Unexpected answer");
        }
    }

    static int units(int size) {
        return 1;
    }
}
