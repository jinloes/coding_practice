package com.jinloes.practice;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CorrectnessTest {
    @Test
    void resultsAreAscendingNotTraversalOrder() {
        assertThat(Solution.nodesAtDistance(tree(5, 9, 2), 5, 1)).containsExactly(2, 9);
    }
    @Test
    void targetAtRootSearchesDownOnly() {
        assertThat(Solution.nodesAtDistance(tree(1, 2, 3, 4, 5, null, 6), 1, 2)).containsExactly(4, 5, 6);
    }
    @Test
    void crossesIntoOtherSubtrees() {
        assertThat(Solution.nodesAtDistance(tree(1, 2, 3, 4, 5, null, 6), 4, 4)).containsExactly(6);
    }
    @Test
    void distanceBeyondTreeGivesEmpty() {
        assertThat(Solution.nodesAtDistance(tree(1, 2, 3), 2, 5)).isEmpty();
    }
    @Test
    void nullRootGivesEmpty() {
        assertThat(Solution.nodesAtDistance(null, 1, 0)).isEmpty();
    }
    @Test
    void zeroDistanceOnInnerNode() {
        assertThat(Solution.nodesAtDistance(tree(1, 2, 3, 4), 2, 0)).containsExactly(2);
    }
    @Test
    void parentIsOneStepAway() {
        assertThat(Solution.nodesAtDistance(tree(10, 4, 20, 3, 8), 8, 1)).containsExactly(4);
    }
    @Test
    void negativeDistanceIsRejected() {
        Solution.TreeNode root = tree(1, 2, 3);
        assertThatThrownBy(() -> Solution.nodesAtDistance(root, 1, -1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Solution.nodesAtDistance(null, 1, -1)).isInstanceOf(IllegalArgumentException.class);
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
