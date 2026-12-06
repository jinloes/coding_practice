package com.jinloes.practice;

final class Workload {
    static final String UNIT = "call";
    static final int[] SIZES = {4096, 8192, 16384, 32768, 65536};

    private Workload() {}

    static Object prepare(int size) {
        Solution s = new Solution();
        for (int i = 0; i < size; i++) {
            s.recordTweet("x", i);
        }
        return new Object[]{s, size};
    }

    static void run(Object st) {
        Object[] d = (Object[]) st;
        if (((Solution) d[0]).getTweetCountsPerFrequency("minute", "x", 0, (Integer) d[1] - 1).isEmpty()) {
            throw new IllegalStateException();
        }
    }

    static int units(int size) {
        return 1;
    }
}
