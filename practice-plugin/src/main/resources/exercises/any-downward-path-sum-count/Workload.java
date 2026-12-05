package com.jinloes.practice;
import java.util.*;

final class Workload {
    static final String UNIT = "nodes";
    static final int[] SIZES = {1000, 2000, 4000, 8000};

    private Workload() {}

    static Object prepare(int size) {
        Solution.TreeNode root = new Solution.TreeNode(1);
        Solution.TreeNode cur = root;
        for (int i = 1; i < size; i++) {
            cur.left = new Solution.TreeNode(1);
            cur = cur.left;
        }
        return root;
    }

    static void run(Object state) {
        Solution.TreeNode root = (Solution.TreeNode) state;
        if (Solution.countPaths(root, 1) <= 0) throw new IllegalStateException();
    }

    static int units(int size) {
        return 1;
    }
}
