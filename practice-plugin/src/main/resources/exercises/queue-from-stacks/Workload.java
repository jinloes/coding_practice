package com.jinloes.practice;

final class Workload {
    static final String UNIT = "call";
    static final int[] SIZES = {8192, 16384, 32768, 65536, 131072};

    private Workload() {}

    static Object prepare(int size) {
        return size;
    }

    static void run(Object state) {
        int n = (Integer) state;
        Solution queue = new Solution();
        for (int i = 0; i < n; i++) {
            queue.push(i);
        }
        for (int i = 0; i < n; i++) {
            if (queue.pop() != i) {
                throw new IllegalStateException("Unexpected queue order");
            }
        }
    }

    static int units(int size) {
        return 1;
    }
}
