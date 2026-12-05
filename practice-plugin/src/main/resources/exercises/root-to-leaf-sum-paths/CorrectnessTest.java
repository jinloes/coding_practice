package com.jinloes.practice;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayDeque;
import org.junit.jupiter.api.Test;

class CorrectnessTest {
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

    @Test
    void nullRootReturnsEmpty() {
        assertThat(Solution.pathSum(null, 0)).isEmpty();
    }

    @Test
    void singleNodeMatchingTarget() {
        assertThat(Solution.pathSum(tree(7), 7)).hasToString("[[7]]");
    }

    @Test
    void singleNodeNotMatchingTarget() {
        assertThat(Solution.pathSum(tree(7), 8)).isEmpty();
    }

    @Test
    void nonLeafEndpointDoesNotCount() {
        assertThat(Solution.pathSum(tree(1, 2), 1)).isEmpty();
        assertThat(Solution.pathSum(tree(1, null, 2), 1)).isEmpty();
    }

    @Test
    void oneChildNodeContinuesToItsLeaf() {
        assertThat(Solution.pathSum(tree(1, 2), 3)).hasToString("[[1, 2]]");
    }

    @Test
    void pathsComeInLeftToRightOrder() {
        assertThat(Solution.pathSum(tree(1, 3, 2, 2, null, 3), 6)).hasToString("[[1, 3, 2], [1, 2, 3]]");
        assertThat(Solution.pathSum(tree(0, 1, 2, 3, 4, 5, 6), 4)).hasToString("[[0, 1, 3]]");
    }

    @Test
    void negativeValuesAndZeros() {
        Solution.TreeNode root = tree(-2, null, -3);
        assertThat(Solution.pathSum(root, -5)).hasToString("[[-2, -3]]");
        assertThat(Solution.pathSum(tree(1, -2, -3, 1, 3, -2, null, -1), -1)).hasToString("[[1, -2, 1, -1]]");
        assertThat(Solution.pathSum(tree(0, 0, 0), 0)).hasToString("[[0, 0], [0, 0]]");
    }

    @Test
    void sumMayReturnToTargetAfterOvershooting() {
        assertThat(Solution.pathSum(tree(10, 20, null, -25, null, 5), 10)).hasToString("[[10, 20, -25, 5]]");
    }

    @Test
    void largeValuesDoNotOverflow() {
        int max = Integer.MAX_VALUE;
        Solution.TreeNode root = tree(max, max, max);
        assertThat(Solution.pathSum(root, 2L * max)).hasToString("[[2147483647, 2147483647], [2147483647, 2147483647]]");
        assertThat(Solution.pathSum(root, 2L * max - (1L << 32))).isEmpty();
    }

    @Test
    void pathsAreIndependentCopies() {
        Solution.TreeNode root = tree(1, 2, 2);
        java.util.List<java.util.List<Integer>> result = Solution.pathSum(root, 3);
        assertThat(result).hasSize(2);
        assertThat(result.get(0)).containsExactly(1, 2);
        assertThat(result.get(1)).containsExactly(1, 2);
        assertThat(result.get(0)).isNotSameAs(result.get(1));
    }

    @Test
    void deepChainHasOneMatchingPath() {
        int depth = 20_000;
        Solution.TreeNode root = new Solution.TreeNode(1);
        Solution.TreeNode current = root;
        for (int i = 1; i < depth; i++) {
            current.left = new Solution.TreeNode(1);
            current = current.left;
        }
        java.util.List<java.util.List<Integer>> result = Solution.pathSum(root, depth);
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).hasSize(depth);
        assertThat(Solution.pathSum(root, depth - 1)).isEmpty();
    }
}
