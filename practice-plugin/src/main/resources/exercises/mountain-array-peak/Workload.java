package com.jinloes.practice;

/**
 * Scaling workload for Mountain Array Peak Index. Input construction happens in prepare,
 * outside the timed region.
 */
final class Workload {
    static final String UNIT = "query";
    static final int[] SIZES = {20_000, 40_000, 80_000, 160_000, 320_000};

    private Workload() {}

    static Object prepare(int size) {
        int peak = size * 3 / 5;
        int[] heights = new int[size];
        for (int i = 0; i < size; i++) {
            heights[i] = i <= peak ? i : 2 * peak - i;
        }
        return heights;
    }

    static void run(Object state) {
        int[] heights = (int[]) state;
        int expected = heights.length * 3 / 5;
        for (int i = 0; i < heights.length; i++) {
            if (Solution.peakIndex(heights) != expected) {
                throw new IllegalStateException("Wrong peak index");
            }
        }
    }

    static int units(int size) {
        return size;
    }
}
