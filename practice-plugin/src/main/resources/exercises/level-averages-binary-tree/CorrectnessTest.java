package com.jinloes.practice;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class CorrectnessTest {
    @Test
    void totalsBeyondIntRangeAreExact() {
        assertThat(Solution.levelAverages(tree(Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE))).containsExactly((double) Integer.MAX_VALUE, (double) Integer.MAX_VALUE);
        assertThat(Solution.levelAverages(tree(Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE))).containsExactly((double) Integer.MIN_VALUE, (double) Integer.MIN_VALUE);
    }
    @Test
    void averagesOnlyPresentNodes() {
        assertThat(Solution.levelAverages(tree(1, 2, null, 3))).containsExactly(1.0, 2.0, 3.0);
    }
    @Test
    void handlesNegativeValues() {
        assertThat(Solution.levelAverages(tree(-4, -2, -6, 1, 2))).containsExactly(-4.0, -4.0, 1.5);
    }
    @Test
    void keepsFractionalAverages() {
        assertThat(Solution.levelAverages(tree(1, 2, 2))).containsExactly(1.0, 2.0);
        assertThat(Solution.levelAverages(tree(0, 1, 2, 3, 4, 5, 6, 7))).containsExactly(0.0, 1.5, 4.5, 7.0);
    }
    @Test
    void reportsLevelsTopToBottom() {
        assertThat(Solution.levelAverages(tree(10, 1, null, 100, null, 1000))).containsExactly(10.0, 1.0, 100.0, 1000.0);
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
