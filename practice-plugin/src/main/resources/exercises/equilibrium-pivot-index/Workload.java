package com.jinloes.practice;

/** Scaling workload for Equilibrium Pivot Index: full linear scan over size elements. */
final class Workload {
    static final String UNIT = "array";
    static final int[] SIZES = {32768, 65536, 131072, 262144};

    private Workload() {
    }

    static Object prepare(int size) {
        int[] numbers = new int[size];
        for (int i = 0; i < size; i++) {
            numbers[i] = (i % 7) + 1;
        }
        return numbers;
    }

    static void run(Object state) {
        int[] numbers = (int[]) state;
        int pivot = new Solution().pivotIndex(numbers);
        if (pivot < -1 || pivot >= numbers.length) {
            throw new IllegalStateException("Unexpected pivot: " + pivot);
        }
    }

    static int units(int size) {
        return 1;
    }
}
