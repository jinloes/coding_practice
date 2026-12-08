package com.jinloes.practice;

import java.util.Random;

/** Scaling workload for Mutable Range Sum Query: O(size) point updates and range-sum queries. */
final class Workload {
    static final String UNIT = "operation";
    static final int[] SIZES = {4096, 8192, 16384, 32768};

    private Workload() {
    }

    static Object prepare(int size) {
        Random random = new Random(size);
        int[] values = new int[size];
        for (int i = 0; i < size; i++) {
            values[i] = random.nextInt(1000) - 500;
        }
        return values;
    }

    static void run(Object state) {
        int[] values = (int[]) state;
        int size = values.length;
        Solution bit = new Solution(values);
        long checksum = 0;
        for (int i = 0; i < size; i++) {
            int idx = (i * 37) % size;
            bit.update(idx, (i % 101) - 50);
            int left = (i * 19) % size;
            int right = left + ((i * 13) % (size - left));
            checksum += bit.sumRange(left, right);
        }
        if (checksum == Long.MIN_VALUE + 1) {
            throw new IllegalStateException("Unexpected checksum");
        }
    }

    static int units(int size) {
        return size * 2;
    }
}
