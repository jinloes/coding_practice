package com.jinloes.practice;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ExamplesTest {
    @Test
    void goesUpThenDown() {
        assertThat(Solution.nodesAtDistance(tree(1, 2, 3, 4, 5, null, 6), 5, 2)).containsExactly(1, 4);
    }
    @Test
    void zeroDistanceReturnsTarget() {
        assertThat(Solution.nodesAtDistance(tree(7), 7, 0)).containsExactly(7);
    }
    @Test
    void missingTargetGivesEmpty() {
        assertThat(Solution.nodesAtDistance(tree(1, 2), 9, 1)).isEmpty();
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
