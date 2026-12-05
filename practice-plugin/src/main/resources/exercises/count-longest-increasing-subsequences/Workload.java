package com.jinloes.practice;

/**
 * Scaling workload for Count of Longest Increasing Subsequences. The input is a strictly
 * increasing run, so the answer is always 1 while the quadratic scan still visits every pair.
 */
final class Workload {
    static final String UNIT = "element";
    static final int[] SIZES = {256, 512, 1024, 2048, 4096};

    private Workload() {}

    static Object prepare(int size) {
        int[] numbers = new int[size];
        for (int i = 0; i < size; i++) {
            numbers[i] = i;
        }
        return numbers;
    }

    static void run(Object state) {
        long count = Solution.countLongest((int[]) state);
        if (count != 1L) {
            throw new IllegalStateException("Expected exactly one longest chain");
        }
    }

    static int units(int size) {
        return 1;
    }
}
