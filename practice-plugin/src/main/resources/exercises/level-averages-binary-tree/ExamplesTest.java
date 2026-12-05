package com.jinloes.practice;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void averagesEachLevel() {
        assertThat(Solution.levelAverages(tree(8, 4, 6, 1, null, 3, 9))).containsExactly(8.0, 5.0, 13.0 / 3);
    }
    @Test
    void singleNodeAverage() {
        assertThat(Solution.levelAverages(tree(5))).containsExactly(5.0);
    }
    @Test
    void emptyTreeHasNoLevels() {
        assertThat(Solution.levelAverages(null)).isEmpty();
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
