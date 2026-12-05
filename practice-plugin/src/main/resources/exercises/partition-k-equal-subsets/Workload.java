package com.jinloes.practice;

/**
 * Scaling workload for Partition Into K Equal Subsets. One small fixed instance is solved "size"
 * times, so time grows linearly with size and nothing is retained.
 */
final class Workload {
    static final String UNIT = "run";
    static final int[] SIZES = {16, 32, 64, 128, 256};

    private Workload() {}

    static Object prepare(int size) {
        return size;
    }

    static void run(Object state) {
        int repeats = (Integer) state;
        int[] numbers = {6, 5, 4, 3, 3, 3, 2, 2, 2};
        boolean all = true;
        for (int i = 0; i < repeats; i++) {
            all &= Solution.canPartition(numbers, 3);
        }
        if (!all) {
            throw new IllegalStateException("Expected a valid partition");
        }
    }

    static int units(int size) {
        return size;
    }
}
