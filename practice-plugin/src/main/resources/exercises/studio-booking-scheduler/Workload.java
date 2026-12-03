package com.jinloes.practice;

/**
 * Scaling workload for Studio Booking Scheduler. Input construction happens in prepare,
 * outside the timed region, so only the learner's own work is measured.
 */
final class Workload {
    static final String UNIT = "call";
    static final int[] SIZES = {4096, 8192, 16384, 32768, 65536, 131072};

    private Workload() {
    }

    static Object prepare(int size) {
        int[][] bookings = new int[size][];
        for (int i = 0; i < size; i++) {
            bookings[i] = new int[]{i, i + 4};
        }
        shuffle(bookings);
        return bookings;
    }

    static void run(Object state) {
        int[][] bookings = (int[][]) state;
        int[] assigned = Solution.assignStudios(bookings, 1, 2, 2);
        if (assigned.length != bookings.length) {
            throw new IllegalStateException("Unexpected assignment length");
        }
    }

    private static void shuffle(int[][] items) {
        int seed = 12345;
        for (int i = items.length - 1; i > 0; i--) {
            seed = seed * 1664525 + 1013904223;
            int j = (seed >>> 1) % (i + 1);
            int[] swap = items[i];
            items[i] = items[j];
            items[j] = swap;
        }
    }

    static int units(int size) {
        return 1;
    }
}
