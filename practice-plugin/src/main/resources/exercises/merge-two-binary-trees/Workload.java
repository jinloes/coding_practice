package com.jinloes.practice;
import java.util.*;

final class Workload {
    static final String UNIT = "nodes";
    static final int[] SIZES = {1000, 2000, 4000, 8000};

    private Workload() {}

    static Object prepare(int size) {
        return new Solution.TreeNode[] {complete(size, 1), complete(size, 2)};
    }

    private static Solution.TreeNode complete(int size, int value) {
        Solution.TreeNode[] nodes = new Solution.TreeNode[size];
        for (int i = 0; i < size; i++) nodes[i] = new Solution.TreeNode(value);
        for (int i = 0; i < size; i++) {
            if (2 * i + 1 < size) nodes[i].left = nodes[2 * i + 1];
            if (2 * i + 2 < size) nodes[i].right = nodes[2 * i + 2];
        }
        return nodes[0];
    }

    static void run(Object state) {
        Solution.TreeNode[] trees = (Solution.TreeNode[]) state;
        if (Solution.mergeTrees(trees[0], trees[1]).value != 3) throw new IllegalStateException();
    }

    static int units(int size) {
        return 1;
    }
}
