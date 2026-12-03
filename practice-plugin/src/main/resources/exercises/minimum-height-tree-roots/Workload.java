package com.jinloes.practice;

final class Workload {
    static final String UNIT = "call";
    static final int[] SIZES = {4096, 8192, 16384, 32768, 65536};

    private Workload() {}

    static Object prepare(int size) {
        int[][] edges = new int[size - 1][2];
        for (int i = 0; i < size - 1; i++) {
            edges[i][0] = i;
            edges[i][1] = i + 1;
        }
        return new Object[]{size, edges};
    }

    static void run(Object state) {
        Object[] pair = (Object[]) state;
        int n = (Integer) pair[0];
        if (Solution.findMinHeightRoots(n, (int[][]) pair[1]).size() != 2) {
            throw new IllegalStateException("Unexpected root count");
        }
    }

    static int units(int size) {
        return 1;
    }
}
