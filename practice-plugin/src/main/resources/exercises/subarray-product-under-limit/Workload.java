package com.jinloes.practice;

/**
 * Scaling workload for Subarray Product Under Limit. Input construction happens in prepare,
 * outside the timed region.
 */
final class Workload {
    static final String UNIT = "call";
    static final int[] SIZES = {20_000, 40_000, 80_000, 160_000, 320_000};

    private Workload() {}

    static Object prepare(int size) {
        int[] numbers = new int[size];
        for (int i = 0; i < size; i++) {
            numbers[i] = 1 + (i % 4);
        }
        return numbers;
    }

    static void run(Object state) {
        int[] numbers = (int[]) state;
        if (Solution.countUnder(numbers, 1_000) < 0) {
            throw new IllegalStateException("Unexpected count");
        }
    }

    static int units(int size) {
        return 1;
    }
}
