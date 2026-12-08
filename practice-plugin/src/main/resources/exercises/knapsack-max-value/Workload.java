package com.jinloes.practice;

import java.util.Random;

/** Scaling workload for Zero-One Knapsack Max Value: size items with capacity = size. */
final class Workload {
    static final String UNIT = "instance";
    static final int[] SIZES = {128, 256, 512, 1024};

    private Workload() {
    }

    static Object prepare(int size) {
        Random random = new Random(size);
        int[] weights = new int[size];
        int[] values = new int[size];
        for (int i = 0; i < size; i++) {
            weights[i] = 1 + random.nextInt(Math.max(2, size / 4));
            values[i] = 1 + random.nextInt(size * 2);
        }
        return new Object[]{weights, values, size};
    }

    static void run(Object state) {
        Object[] data = (Object[]) state;
        int[] weights = (int[]) data[0];
        int[] values = (int[]) data[1];
        int capacity = (Integer) data[2];
        long best = new Solution().maxValue(weights, values, capacity);
        if (best <= 0) {
            throw new IllegalStateException("Expected positive value");
        }
    }

    static int units(int size) {
        return 1;
    }
}
