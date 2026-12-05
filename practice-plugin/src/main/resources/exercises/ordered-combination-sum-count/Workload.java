package com.jinloes.practice;

/**
 * Scaling workload for Ordered Combination Sum Count. A single step size of 1 keeps the answer at
 * exactly 1 while the table grows with the target.
 */
final class Workload {
    static final String UNIT = "target";
    static final int[] SIZES = {4096, 8192, 16384, 32768, 65536};

    private Workload() {}

    static Object prepare(int size) {
        return size;
    }

    static void run(Object state) {
        int target = (Integer) state;
        long ways = Solution.countOrdered(new int[] {1}, target);
        if (ways != 1L) {
            throw new IllegalStateException("Expected exactly one sequence");
        }
    }

    static int units(int size) {
        return 1;
    }
}
