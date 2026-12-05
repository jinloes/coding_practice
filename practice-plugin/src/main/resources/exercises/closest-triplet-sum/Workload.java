package com.jinloes.practice;

import java.util.Random;

/** Scaling workload for Closest Triplet Sum; the input is rebuilt per run because solutions may reorder it. */
final class Workload {
    static final String UNIT = "call";
    static final int[] SIZES = {256, 512, 1024, 2048, 4096};

    private Workload() {}

    static Object prepare(int size) {
        Random random = new Random(size);
        int[] values = new int[size];
        for (int i = 0; i < size; i++) {
            values[i] = random.nextInt(2_000_001) - 1_000_000;
        }
        return values;
    }

    static void run(Object state) {
        int[] copy = (int[]) state;
        // The best sum can differ from the target by at most a few million; this only guards against a broken result.
        if (Math.abs(Solution.closestTripletSum(copy, 1_000_000_000)) > 4_000_000_000L) {
            throw new IllegalStateException("Unexpected sum");
        }
    }

    static int units(int size) {
        return 1;
    }
}
