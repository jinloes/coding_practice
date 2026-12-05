package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;

import static org.assertj.core.api.Assertions.assertThat;

class CorrectnessTest {
    @Test
    void nullRootReturnsEmpty() {
        assertThat(Solution.zigzagLevelOrder(null)).isEmpty();
    }

    @Test
    void singleNode() {
        assertThat(Solution.zigzagLevelOrder(tree(7))).hasToString("[[7]]");
    }

    @Test
    void twoLevels() {
        assertThat(Solution.zigzagLevelOrder(tree(1, 2, 3))).hasToString("[[1], [3, 2]]");
    }

    @Test
    void threeLevelsAlternateBackToLeftToRight() {
        assertThat(Solution.zigzagLevelOrder(tree(1, 2, 3, 4, 5, 6, 7)))
                .hasToString("[[1], [3, 2], [4, 5, 6, 7]]");
    }

    @Test
    void fourLevelsReverseOddLevelsOnly() {
        assertThat(Solution.zigzagLevelOrder(tree(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15)))
                .hasToString("[[1], [3, 2], [4, 5, 6, 7], [15, 14, 13, 12, 11, 10, 9, 8]]");
    }

    @Test
    void missingChildrenKeepGapsOut() {
        assertThat(Solution.zigzagLevelOrder(tree(3, 9, 20, null, null, 15, 7)))
                .hasToString("[[3], [20, 9], [15, 7]]");
    }

    @Test
    void leftSkewedTreeHasSingletonLevels() {
        assertThat(Solution.zigzagLevelOrder(tree(1, 2, null, 3, null, 4)))
                .hasToString("[[1], [2], [3], [4]]");
    }

    @Test
    void rightSkewedTreeHasSingletonLevels() {
        assertThat(Solution.zigzagLevelOrder(tree(1, null, 2, null, 3)))
                .hasToString("[[1], [2], [3]]");
    }

    @Test
    void duplicatesAndNegativesArePreserved() {
        assertThat(Solution.zigzagLevelOrder(tree(0, -1, -1, 5, 5, 6, 6)))
                .hasToString("[[0], [-1, -1], [5, 5, 6, 6]]");
    }

    @Test
    void sparseLevelReversesOnlyPresentNodes() {
        assertThat(Solution.zigzagLevelOrder(tree(1, 2, 3, null, 4, 5)))
                .hasToString("[[1], [3, 2], [4, 5]]");
    }

    @Test
    void deepSkewedTreeDoesNotOverflowStack() {
        Solution.TreeNode root = new Solution.TreeNode(0);
        Solution.TreeNode cur = root;
        for (int i = 1; i < 50_000; i++) {
            cur.left = new Solution.TreeNode(i);
            cur = cur.left;
        }
        assertThat(Solution.zigzagLevelOrder(root)).hasSize(50_000);
    }

    private static Solution.TreeNode tree(Integer... levels) {
        if (levels.length == 0 || levels[0] == null) {
            return null;
        }
        Solution.TreeNode root = new Solution.TreeNode(levels[0]);
        ArrayDeque<Solution.TreeNode> queue = new ArrayDeque<>();
        queue.add(root);
        int index = 1;
        while (!queue.isEmpty() && index < levels.length) {
            Solution.TreeNode node = queue.poll();
            if (index < levels.length && levels[index] != null) {
                node.left = new Solution.TreeNode(levels[index]);
                queue.add(node.left);
            }
            index++;
            if (index < levels.length && levels[index] != null) {
                node.right = new Solution.TreeNode(levels[index]);
                queue.add(node.right);
            }
            index++;
        }
        return root;
    }
}
