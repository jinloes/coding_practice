package com.jinloes.practice;

final class Workload {
    static final String UNIT = "call";
    static final int[] SIZES = {4096, 8192, 16384, 32768, 65536};

    private Workload() {}

    static Object prepare(int size) {
        Solution.TreeNode[] nodes = new Solution.TreeNode[size];
        for (int i = 0; i < size; i++) nodes[i] = new Solution.TreeNode(1);
        for (int i = 0; i < size; i++) {
            int l = 2 * i + 1, r = 2 * i + 2;
            if (l < size) nodes[i].left = nodes[l];
            if (r < size) nodes[i].right = nodes[r];
        }
        return nodes[0];
    }

    static void run(Object st) {
        if (Solution.hasPathSum((Solution.TreeNode) st, -1)) {
            throw new IllegalStateException();
        }
    }

    static int units(int size) {
        return 1;
    }
}
