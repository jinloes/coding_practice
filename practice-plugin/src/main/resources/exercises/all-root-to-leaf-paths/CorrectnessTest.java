package com.jinloes.practice;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class CorrectnessTest {
    @Test
    void keepsNegativeSignsAndMultiDigitValues() {
        assertThat(Solution.rootToLeafPaths(tree(-10, 25, -3))).containsExactly("-10->25", "-10->-3");
    }
    @Test
    void usesLeftToRightOrderNotSortedOrder() {
        assertThat(Solution.rootToLeafPaths(tree(1, 3, 2))).containsExactly("1->3", "1->2");
    }
    @Test
    void nodeWithOneChildIsNotALeaf() {
        assertThat(Solution.rootToLeafPaths(tree(1, 2))).containsExactly("1->2");
        assertThat(Solution.rootToLeafPaths(tree(1, null, 2))).containsExactly("1->2");
    }
    @Test
    void followsDeepSingleChain() {
        assertThat(Solution.rootToLeafPaths(tree(1, 2, null, 3, null, 4))).containsExactly("1->2->3->4");
    }
    @Test
    void reportsEveryLeafOfFullTree() {
        assertThat(Solution.rootToLeafPaths(tree(1, 2, 3, 4, 5, 6, 7))).containsExactly("1->2->4", "1->2->5", "1->3->6", "1->3->7");
    }
    @Test
    void unevenDepthsKeepPathsSeparate() {
        assertThat(Solution.rootToLeafPaths(tree(8, 4, 9, null, 6, null, 2, 5))).containsExactly("8->4->6->5", "8->9->2");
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
