package com.jinloes.practice;

/**
 * Scaling workload. Input construction happens in prepare, outside the timed region.
 */
final class Workload {
    static final String UNIT = "call";
    static final int[] SIZES = {16384, 32768, 65536, 131072, 262144};

    private Workload() {}

    /** Builds a complete binary tree of ones so the height stays logarithmic. */
    static Solution.TreeNode complete(int size) {
        Solution.TreeNode[] nodes = new Solution.TreeNode[size];
        for (int i = 0; i < size; i++) {
            nodes[i] = new Solution.TreeNode(1);
        }
        for (int i = 0; i < size; i++) {
            if (2 * i + 1 < size) nodes[i].left = nodes[2 * i + 1];
            if (2 * i + 2 < size) nodes[i].right = nodes[2 * i + 2];
        }
        return nodes[0];
    }

    static Object prepare(int size) {
        // SIZES are 2^k, so size - 1 builds a perfect binary tree of 2^k - 1 nodes at depth k.
        int nodes = size - 1;
        int levels = 32 - Integer.numberOfLeadingZeros(nodes);
        return new Object[] {complete(nodes), levels, size / 2};
    }

    static void run(Object state) {
        Object[] parts = (Object[]) state;
        int count = Solution.pathSum((Solution.TreeNode) parts[0], (Integer) parts[1]).size();
        if (count != (Integer) parts[2]) {
            throw new IllegalStateException("Unexpected path count " + count);
        }
    }

    static int units(int size) {
        return 1;
    }
}
