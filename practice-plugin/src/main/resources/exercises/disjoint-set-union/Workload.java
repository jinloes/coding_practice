package com.jinloes.practice;

/** Scaling workload for Disjoint Set Union: O(size) union and query operations over size elements. */
final class Workload {
    static final String UNIT = "operation";
    static final int[] SIZES = {4096, 8192, 16384, 32768};

    private Workload() {
    }

    static Object prepare(int size) {
        return new int[]{size};
    }

    static void run(Object state) {
        int size = ((int[]) state)[0];
        Solution dsu = new Solution(size);
        long checksum = 0;
        for (int i = 0; i < size - 1; i++) {
            if (dsu.union(i, i + 1)) {
                checksum++;
            }
            if (dsu.connected(0, i + 1)) {
                checksum += dsu.componentSize(i + 1);
            }
        }
        if (checksum == Long.MIN_VALUE + 1) {
            throw new IllegalStateException("Unexpected checksum");
        }
    }

    static int units(int size) {
        return size;
    }
}
