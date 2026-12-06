package com.jinloes.practice;

final class Workload {
    static final String UNIT = "node";
    static final int[] SIZES = {2048, 4096, 8192, 16384, 32768};

    private Workload() {}

    static Object prepare(int size) {
        int chunks = size / 16;
        Solution.TreeNode root = new Solution.TreeNode(1, subtree(15), null);
        Solution.TreeNode cur = root;
        for (int i = 1; i < chunks; i++) {
            cur.right = new Solution.TreeNode(0, subtree(15), null);
            cur = cur.right;
        }
        return root;
    }

    private static Solution.TreeNode subtree(int count) {
        if (count <= 0) return null;
        int left = (count - 1) / 2;
        return new Solution.TreeNode(0, subtree(left), subtree(count - 1 - left));
    }

    static void run(Object state) {
        Solution.TreeNode root = (Solution.TreeNode) state;
        for (int rep = 0; rep < 8; rep++) {
            if (Solution.countRootPrefixes(root, 1) <= 0) {
                throw new IllegalStateException();
            }
        }
    }

    static int units(int size) {
        return 1;
    }
}

