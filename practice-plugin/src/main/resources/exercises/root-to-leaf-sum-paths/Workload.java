package com.jinloes.practice;

/**
 * Scaling workload. Input construction happens in prepare, outside the timed region.
 */
final class Workload {
    static final String UNIT = "call";
    static final int[] SIZES = {16383, 32767, 65535, 131071, 262143};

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
        // SIZES are 2^k - 1, so every leaf sits at depth k and the root-to-leaf sum is k.
        int levels = 32 - Integer.numberOfLeadingZeros(size);
        return new Object[] {complete(size), levels, (size + 1) / 2};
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
