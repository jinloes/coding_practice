package com.jinloes.practice;

import java.util.Random;

/** Scaling workload for Immutable Range Sum Query: one build plus many queries over size elements. */
final class Workload {
    static final String UNIT = "call";
    static final int[] SIZES = {16384, 32768, 65536, 131072, 262144};

    private Workload() {}

    static Object prepare(int size) {
        Random random = new Random(size);
        int[] values = new int[size];
        for (int i = 0; i < size; i++) {
            values[i] = random.nextInt();
        }
        return new Object[]{new Solution(values), size};
    }

    static void run(Object state) {
        Object[] data = (Object[]) state;
        Solution solution = (Solution) data[0];
        int size = (Integer) data[1];
        long checksum = 0;
        for (int i = 0; i < 32768; i++) {
            int left = (i * 31) % size;
            int right = left + ((i * 17) % (size - left));
            checksum += solution.sumRange(left, right);
        }
        if (checksum == Long.MIN_VALUE + 1) {
            throw new IllegalStateException("Unexpected checksum");
        }
    }

    static int units(int size) {
        return 1;
    }
}
