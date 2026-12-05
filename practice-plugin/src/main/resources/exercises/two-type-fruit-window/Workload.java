package com.jinloes.practice;

/**
 * Scaling workload for Two-Type Fruit Window. Input construction happens in prepare,
 * outside the timed region.
 */
final class Workload {
    static final String UNIT = "call";
    static final int[] SIZES = {20_000, 40_000, 80_000, 160_000, 320_000};

    private Workload() {}

    static Object prepare(int size) {
        int[] trees = new int[size];
        for (int i = 0; i < size; i++) {
            trees[i] = (i / 7) % 5;
        }
        return trees;
    }

    static void run(Object state) {
        int[] trees = (int[]) state;
        int best = Solution.longestTwoTypes(trees);
        if (best < 1 || best > trees.length) {
            throw new IllegalStateException("Unexpected length " + best);
        }
    }

    static int units(int size) {
        return 1;
    }
}
