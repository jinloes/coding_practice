package com.jinloes.practice;

import java.util.Random;

/** Scaling workload for Rotate Array Right; the array is rebuilt each run because rotation mutates it. */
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
        int[] copy = (int[]) state;
        Solution.rotate(copy, copy.length / 3 + 1);
        if (copy.length == 0) {
            throw new IllegalStateException("Unexpected result");
        }
    }

    static int units(int size) {
        return 1;
    }
}
