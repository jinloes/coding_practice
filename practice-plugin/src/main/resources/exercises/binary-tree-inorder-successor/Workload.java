package com.jinloes.practice;

final class Workload {
    static final String UNIT = "node";
    static final int[] SIZES = {2048, 4096, 8192, 16384, 32768};

    private Workload() {}

    record State(Solution.TreeNode root, Solution.TreeNode target) {}

    static Object prepare(int size) {
        Solution.TreeNode root = balanced(0, size - 1);
        Solution.TreeNode rightmost = root;
        while (rightmost.right != null) rightmost = rightmost.right;
        return new State(root, rightmost);
    }

    private static Solution.TreeNode balanced(int low, int high) {
        if (low > high) return null;
        int mid = (low + high) >>> 1;
        return new Solution.TreeNode(mid, balanced(low, mid - 1), balanced(mid + 1, high));
    }

    static void run(Object state) {
        State s = (State) state;
        for (int rep = 0; rep < 8; rep++) {
            Solution.inorderSuccessor(s.root, s.target);
        }
    }

    static int units(int size) {
        return 1;
    }
}

