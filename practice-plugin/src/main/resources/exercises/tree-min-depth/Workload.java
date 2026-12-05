package com.jinloes.practice;

/**
 * Scaling workload. Input construction happens in prepare, outside the timed region.
 */
final class Workload {
    static final String UNIT = "call";
    static final int[] SIZES = {32768, 65536, 131072, 262144, 524288};

    private Workload() {}

    /** Builds a complete binary tree so the height stays logarithmic. */
    static Solution.TreeNode complete(int size) {
        Solution.TreeNode[] nodes = new Solution.TreeNode[size];
        for (int i = 0; i < size; i++) {
            nodes[i] = new Solution.TreeNode(i + 1);
        }
        for (int i = 0; i < size; i++) {
            if (2 * i + 1 < size) nodes[i].left = nodes[2 * i + 1];
            if (2 * i + 2 < size) nodes[i].right = nodes[2 * i + 2];
        }
        return nodes[0];
    }

    static Object prepare(int size) {
        // SIZES are powers of two: the last level holds a single node, so the shallowest leaf is one level up.
        int height = 32 - Integer.numberOfLeadingZeros(size);
        return new Object[] {complete(size), height - 1};
    }

    static void run(Object state) {
        Object[] parts = (Object[]) state;
        int depth = Solution.minDepth((Solution.TreeNode) parts[0]);
        if (depth != (Integer) parts[1]) {
            throw new IllegalStateException("Unexpected min depth " + depth);
        }
    }

    static int units(int size) {
        return 1;
    }
}
