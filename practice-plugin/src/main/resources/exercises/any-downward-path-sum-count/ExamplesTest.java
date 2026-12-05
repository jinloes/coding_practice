package com.jinloes.practice;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void countsPathsStartingAnywhere() {
        assertThat(Solution.countPaths(tree(1, -2, -3, 1, 3, -2, null, -1), -1)).isEqualTo(4);
    }
    @Test
    void zeroValuesCountEveryWindow() {
        assertThat(Solution.countPaths(tree(0, 0, 0), 0)).isEqualTo(5);
    }
    @Test
    void emptyTreeHasNoPaths() {
        assertThat(Solution.countPaths(null, 0)).isEqualTo(0);
    }
    private static Solution.TreeNode tree(Integer... levels) {
        if (levels.length == 0 || levels[0] == null) return null;
        Solution.TreeNode root = new Solution.TreeNode(levels[0]);
        ArrayDeque<Solution.TreeNode> q = new ArrayDeque<>();
        q.add(root);
        int i = 1;
        while (!q.isEmpty() && i < levels.length) {
            Solution.TreeNode n = q.poll();
            if (levels[i] != null) { n.left = new Solution.TreeNode(levels[i]); q.add(n.left); }
            i++;
            if (i < levels.length && levels[i] != null) { n.right = new Solution.TreeNode(levels[i]); q.add(n.right); }
            i++;
        }
        return root;
    }
}
