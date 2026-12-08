package com.jinloes.practice;

/** Scaling workload for Bipartite Graph Check: sparse bipartite graph over size vertices. */
final class Workload {
    static final String UNIT = "graph";
    static final int[] SIZES = {4096, 8192, 16384, 32768};

    private Workload() {
    }

    static Object prepare(int size) {
        int edgeCount = size + (size / 2);
        int[][] edges = new int[edgeCount][2];
        int idx = 0;
        for (int i = 0; i < size; i++) {
            edges[idx][0] = i;
            edges[idx][1] = (i + 1) % size;
            idx++;
        }
        for (int i = 0; i < size / 2; i++) {
            int even = i * 2;
            int odd = ((i * 2) + 3) % size;
            edges[idx][0] = even;
            edges[idx][1] = odd;
            idx++;
        }
        return new Object[]{size, edges};
    }

    static void run(Object state) {
        Object[] data = (Object[]) state;
        int size = (Integer) data[0];
        int[][] edges = (int[][]) data[1];
        if (!new Solution().isBipartite(size, edges)) {
            throw new IllegalStateException("Expected bipartite graph");
        }
    }

    static int units(int size) {
        return 1;
    }
}
