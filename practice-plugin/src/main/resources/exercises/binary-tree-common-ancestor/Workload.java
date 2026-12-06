package com.jinloes.practice;

final class Workload {
    static final String UNIT = "call";
    static final int[] SIZES = {2048, 4096, 8192, 16384, 32768};

    private Workload() {}

    static Object prepare(int size) {
        Solution.TreeNode root = balanced(0, size - 1);
        Solution.TreeNode leftmost = root;
        while (leftmost.left != null) leftmost = leftmost.left;
        Solution.TreeNode rightmost = root;
        while (rightmost.right != null) rightmost = rightmost.right;
        return new Object[]{root, leftmost, rightmost};
    }

    private static Solution.TreeNode balanced(int low, int high) {
        if (low > high) return null;
        int mid = (low + high) >>> 1;
        return new Solution.TreeNode(mid, balanced(low, mid - 1), balanced(mid + 1, high));
    }

    static void run(Object st) {
        Object[] d = (Object[]) st;
        Solution.TreeNode root = (Solution.TreeNode) d[0];
        Solution.TreeNode a = (Solution.TreeNode) d[1];
        Solution.TreeNode b = (Solution.TreeNode) d[2];
        for (int rep = 0; rep < 8; rep++) {
            if (Solution.lowestCommonAncestor(root, a, b) == null) {
                throw new IllegalStateException();
            }
        }
    }

    static int units(int size) {
        return 1;
    }
}
