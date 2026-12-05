package com.jinloes.practice;
import java.util.*;

final class Workload {
    static final String UNIT = "nodes";
    static final int[] SIZES = {1000, 2000, 4000, 8000};

    private Workload() {}

    static Object prepare(int size) {
        Solution.TreeNode[] nodes = new Solution.TreeNode[size];
        for (int i = 0; i < size; i++) nodes[i] = new Solution.TreeNode(i);
        for (int i = 0; i < size; i++) {
            if (2 * i + 1 < size) nodes[i].left = nodes[2 * i + 1];
            if (2 * i + 2 < size) nodes[i].right = nodes[2 * i + 2];
        }
        return new Object[] {nodes[0], size / 2};
    }

    static void run(Object state) {
        Object[] s = (Object[]) state;
        if (Solution.nodesAtDistance((Solution.TreeNode) s[0], (Integer) s[1], 4).isEmpty()) throw new IllegalStateException();
    }

    static int units(int size) {
        return 1;
    }
}
