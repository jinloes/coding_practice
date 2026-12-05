package com.jinloes.practice;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class CorrectnessTest {
    @Test
    void singleNode() {
        assertThat(Solution.maxWidth(tree(9))).isEqualTo(1);
    }
    @Test
    void fullLevelWidth() {
        assertThat(Solution.maxWidth(tree(1, 2, 3, 4, 5, 6, 7))).isEqualTo(4);
    }
    @Test
    void widestLevelNeedNotBeLast() {
        assertThat(Solution.maxWidth(tree(1, 2, 3, 4, null, null, 5, 6))).isEqualTo(4);
    }
    @Test
    void outsideGapsDoNotCount() {
        assertThat(Solution.maxWidth(tree(1, null, 3, null, 5, 6))).isEqualTo(1);
        assertThat(Solution.maxWidth(tree(1, 2, 3, null, 5, null, 6))).isEqualTo(3);
    }
    @Test
    void gapsInsideOneSubtreeCount() {
        assertThat(Solution.maxWidth(tree(1, 2, null, 3, null, 4, 5, 6, null, null, 7))).isEqualTo(4);
    }
    @Test
    void longSingleChainStaysWidthOne() {
        Solution.TreeNode root = new Solution.TreeNode(0);
        Solution.TreeNode cur = root;
        for (int i = 1; i < 2000; i++) {
            cur.left = new Solution.TreeNode(i);
            cur = cur.left;
        }
        assertThat(Solution.maxWidth(root)).isEqualTo(1);
    }
    @Test
    void widthBeyondIntRange() {
        int depth = 40;
        Solution.TreeNode root = new Solution.TreeNode(0);
        Solution.TreeNode left = root;
        Solution.TreeNode right = root;
        for (int i = 1; i <= depth; i++) {
            left.left = new Solution.TreeNode(i);
            left = left.left;
            right.right = new Solution.TreeNode(-i);
            right = right.right;
        }
        assertThat(Solution.maxWidth(root)).isEqualTo(1L << depth);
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
