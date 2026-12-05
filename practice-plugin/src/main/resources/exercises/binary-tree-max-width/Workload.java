package com.jinloes.practice;
import java.util.*;

final class Workload {
    static final String UNIT = "nodes";
    static final int[] SIZES = {1000, 2000, 4000, 8000};

    private Workload() {}

    static Object prepare(int size) {
        Solution.TreeNode[] nodes = new Solution.TreeNode[size];
        for (int i = 0; i < size; i++) {
            nodes[i] = new Solution.TreeNode(i);
            if (i > 0) {
                Solution.TreeNode parent = nodes[(i - 1) / 2];
                if ((i & 1) == 1) {
                    parent.left = nodes[i];
                } else {
                    parent.right = nodes[i];
                }
            }
        }
        return nodes[0];
    }

    static void run(Object state) {
        if (Solution.maxWidth((Solution.TreeNode) state) <= 0) throw new IllegalStateException();
    }

    static int units(int size) {
        return 1;
    }
}
