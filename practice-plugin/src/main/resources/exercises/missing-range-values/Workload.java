package com.jinloes.practice;

/** Scaling workload for Find Missing Numbers in Range with constant-size output to measure O(1) auxiliary space. */
final class Workload {
    static final String UNIT = "call";
    static final int[] SIZES = {16384, 32768, 65536, 131072, 262144};

    private Workload() {}

    static Object prepare(int size) {
        int[] values = new int[size];
        for (int i = 0; i < size; i++) {
            values[i] = i + 1;
        }
        values[size - 1] = 1;
        values[size - 2] = 2;
        return values;
    }

    static void run(Object state) {
        int[] values = (int[]) state;
        if (Solution.findMissing(values).size() != 2) {
            throw new IllegalStateException("Unexpected missing count");
        }
    }

    static int units(int size) {
        return 1;
    }
}
