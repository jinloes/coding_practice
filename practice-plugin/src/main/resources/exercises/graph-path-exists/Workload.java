package com.jinloes.practice;

/** Scaling workload for Graph Path Exists: sparse undirected graph traversal over size vertices. */
final class Workload {
    static final String UNIT = "graph";
    static final int[] SIZES = {4096, 8192, 16384, 32768};

    private Workload() {
    }

    static Object prepare(int size) {
        int edgeCount = (size - 1) + (size / 4);
        int[][] edges = new int[edgeCount][2];
        int idx = 0;
        for (int i = 0; i < size - 1; i++) {
            edges[idx][0] = i;
            edges[idx][1] = i + 1;
            idx++;
        }
        for (int i = 0; i < size / 4; i++) {
            int u = i * 4;
            int v = Math.min(size - 1, u + 2);
            edges[idx][0] = u;
            edges[idx][1] = v;
            idx++;
        }
        return new Object[]{size, edges};
    }

    static void run(Object state) {
        Object[] data = (Object[]) state;
        int size = (Integer) data[0];
        int[][] edges = (int[][]) data[1];
        boolean reachable = new Solution().hasPath(size, edges, 0, size - 1);
        if (!reachable) {
            throw new IllegalStateException("Expected connected graph");
        }
    }

    static int units(int size) {
        return 1;
    }
}
