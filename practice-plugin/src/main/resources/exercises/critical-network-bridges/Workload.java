package com.jinloes.practice;

import java.util.List;

/** Scaling workload for Critical Network Bridges: two large rings linked by one bridge over size vertices. */
final class Workload {
    static final String UNIT = "graph";
    static final int[] SIZES = {4096, 8192, 16384, 32768};

    private Workload() {
    }

    static Object prepare(int size) {
        int half = size / 2;
        int[][] edges = new int[size + 1][2];
        int idx = 0;
        for (int i = 0; i < half; i++) {
            edges[idx][0] = i;
            edges[idx][1] = (i + 1) % half;
            idx++;
        }
        for (int i = 0; i < half; i++) {
            edges[idx][0] = half + i;
            edges[idx][1] = half + ((i + 1) % half);
            idx++;
        }
        edges[idx][0] = 0;
        edges[idx][1] = half;
        return new Object[]{size, edges};
    }

    static void run(Object state) {
        Object[] data = (Object[]) state;
        int size = (Integer) data[0];
        int[][] edges = (int[][]) data[1];
        List<List<Integer>> bridges = new Solution().findBridges(size, edges);
        if (bridges.size() != 1) {
            throw new IllegalStateException("Expected 1 bridge, found " + bridges.size());
        }
    }

    static int units(int size) {
        return 1;
    }
}
