package com.jinloes.practice;

final class Workload {
    static final String UNIT = "call";
    static final int[] SIZES = {8192, 16384, 32768, 65536, 131072, 262144};

    private Workload() {}

    static Object prepare(int size) {
        return size;
    }

    static void run(Object state) {
        int n = (Integer) state;
        int target = (n * 3) / 4;
        for (int r = 0; r < 2000; r++) {
            if (Solution.firstFailing(n, v -> v >= target) != target) {
                throw new IllegalStateException("Unexpected failing version");
            }
        }
    }

    static int units(int size) {
        return 2000;
    }
}
