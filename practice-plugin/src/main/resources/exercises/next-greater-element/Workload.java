package com.jinloes.practice;

/** Scaling workload for Next Greater Element: descending runs ended by spikes over size elements. */
final class Workload {
    static final String UNIT = "array";
    static final int[] SIZES = {16384, 32768, 65536, 131072};

    private Workload() {
    }

    static Object prepare(int size) {
        int[] values = new int[size];
        for (int i = 0; i < size - 1; i++) {
            values[i] = size - i;
        }
        values[size - 1] = size + 1;
        return values;
    }

    static void run(Object state) {
        int[] values = (int[]) state;
        int[] result = new Solution().nextGreater(values);
        if (result.length != values.length || result[0] != values.length + 1) {
            throw new IllegalStateException("Unexpected next greater output");
        }
    }

    static int units(int size) {
        return 1;
    }
}
