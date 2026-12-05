package com.jinloes.practice;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class CorrectnessTest {
    @Test
    void singleNodeMatchesOrNot() {
        assertThat(Solution.countPaths(tree(5), 5)).isEqualTo(1);
        assertThat(Solution.countPaths(tree(5), 4)).isEqualTo(0);
    }
    @Test
    void pathsCannotTurnThroughAParent() {
        assertThat(Solution.countPaths(tree(1, 2, 3), 6)).isEqualTo(0);
        assertThat(Solution.countPaths(tree(1, 2, 3), 3)).isEqualTo(2);
    }
    @Test
    void repeatedPrefixesAreAllCounted() {
        assertThat(Solution.countPaths(tree(1, -1, null, 1, null, -1), 0)).isEqualTo(4);
    }
    @Test
    void siblingBranchesDoNotShareState() {
        assertThat(Solution.countPaths(tree(0, 5, 5), 0)).isEqualTo(1);
        assertThat(Solution.countPaths(tree(0, 5, 5), 5)).isEqualTo(4);
    }
    @Test
    void supportsNegativeTargets() {
        assertThat(Solution.countPaths(tree(-3, -4, 2), -7)).isEqualTo(1);
    }
    @Test
    void sumsBeyondIntRangeAreExact() {
        assertThat(Solution.countPaths(tree(Integer.MAX_VALUE, Integer.MAX_VALUE), 4294967294L)).isEqualTo(1);
    }
    @Test
    void wrappedIntSumsDoNotMatch() {
        assertThat(Solution.countPaths(tree(Integer.MAX_VALUE, Integer.MAX_VALUE), -2)).isEqualTo(0);
        assertThat(Solution.countPaths(tree(Integer.MIN_VALUE, Integer.MIN_VALUE), 0)).isEqualTo(0);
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
