package com.jinloes.practice;

/**
 * Scaling workload for Interval List Intersections. Input construction happens in prepare,
 * outside the timed region.
 */
final class Workload {
    static final String UNIT = "interval";
    static final int[] SIZES = {50_000, 100_000, 200_000, 400_000, 800_000};

    private Workload() {}

    static Object prepare(int size) {
        int[][] first = new int[size][];
        int[][] second = new int[size][];
        for (int i = 0; i < size; i++) {
            first[i] = new int[] {4 * i, 4 * i + 2};
            second[i] = new int[] {4 * i + 1, 4 * i + 3};
        }
        return new int[][][] {first, second};
    }

    static void run(Object state) {
        int[][][] lists = (int[][][]) state;
        int[][] result = Solution.intersect(lists[0], lists[1]);
        int size = lists[0].length;
        if (result.length != size) {
            throw new IllegalStateException("Expected " + size + " intersections but got " + result.length);
        }
        if (size > 0 && (result[size - 1][0] != 4 * (size - 1) + 1 || result[size - 1][1] != 4 * (size - 1) + 2)) {
            throw new IllegalStateException("Wrong last intersection");
        }
    }

    static int units(int size) {
        return 1;
    }
}
