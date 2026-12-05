package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;

import static org.assertj.core.api.Assertions.assertThat;

class CorrectnessTest {
    @Test
    void nullRootReturnsEmpty() {
        assertThat(Solution.levelOrderBottom(null)).isEmpty();
    }

    @Test
    void singleNode() {
        assertThat(Solution.levelOrderBottom(tree(7))).hasToString("[[7]]");
    }

    @Test
    void twoLevels() {
        assertThat(Solution.levelOrderBottom(tree(1, 2, 3))).hasToString("[[2, 3], [1]]");
    }

    @Test
    void valuesStayLeftToRightInsideEachLevel() {
        assertThat(Solution.levelOrderBottom(tree(1, 2, 3, 4, 5, 6, 7)))
                .hasToString("[[4, 5, 6, 7], [2, 3], [1]]");
    }

    @Test
    void missingChildrenAreSkipped() {
        assertThat(Solution.levelOrderBottom(tree(3, 9, 20, null, null, 15, 7)))
                .hasToString("[[15, 7], [9, 20], [3]]");
    }

    @Test
    void leftSkewedTree() {
        assertThat(Solution.levelOrderBottom(tree(1, 2, null, 3, null, 4)))
                .hasToString("[[4], [3], [2], [1]]");
    }

    @Test
    void rightSkewedTree() {
        assertThat(Solution.levelOrderBottom(tree(1, null, 2, null, 3)))
                .hasToString("[[3], [2], [1]]");
    }

    @Test
    void duplicatesAndNegativesArePreserved() {
        assertThat(Solution.levelOrderBottom(tree(0, -1, -1, 5, 5, 6, 6)))
                .hasToString("[[5, 5, 6, 6], [-1, -1], [0]]");
    }

    @Test
    void sparseDeepLevelKeepsPositionOrder() {
        assertThat(Solution.levelOrderBottom(tree(1, 2, 3, null, 4, 5, null, 6)))
                .hasToString("[[6], [4, 5], [2, 3], [1]]");
    }

    @Test
    void deepSkewedTreeDoesNotOverflowStack() {
        Solution.TreeNode root = new Solution.TreeNode(0);
        Solution.TreeNode cur = root;
        for (int i = 1; i < 50_000; i++) {
            cur.right = new Solution.TreeNode(i);
            cur = cur.right;
        }
        var levels = Solution.levelOrderBottom(root);
        assertThat(levels).hasSize(50_000);
        assertThat(levels.get(0)).containsExactly(49_999);
        assertThat(levels.get(49_999)).containsExactly(0);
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
