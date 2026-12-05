package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;

import static org.assertj.core.api.Assertions.assertThat;

class CorrectnessTest {
    @Test
    void nullRootIsZero() {
        assertThat(Solution.minDepth(null)).isZero();
    }

    @Test
    void singleNodeIsALeaf() {
        assertThat(Solution.minDepth(tree(5))).isEqualTo(1);
    }

    @Test
    void rootWithOnlyLeftChild() {
        assertThat(Solution.minDepth(tree(1, 2))).isEqualTo(2);
    }

    @Test
    void rootWithOnlyRightChild() {
        assertThat(Solution.minDepth(tree(1, null, 2))).isEqualTo(2);
    }

    @Test
    void perfectTreeReachesBottom() {
        assertThat(Solution.minDepth(tree(1, 2, 3, 4, 5, 6, 7))).isEqualTo(3);
    }

    @Test
    void shallowLeafOnTheRightWins() {
        assertThat(Solution.minDepth(tree(1, 2, 3, 4, null, null, null, 5))).isEqualTo(2);
    }

    @Test
    void oneSidedBranchMustNotShortCircuit() {
        assertThat(Solution.minDepth(tree(1, 2, 3, null, 4, null, 5, null, null, null, 6)))
                .isEqualTo(3);
    }

    @Test
    void nearestLeafFarFromRootDespiteLongSpine() {
        assertThat(Solution.minDepth(tree(1, null, 2, null, 3, null, 4, 5, 6))).isEqualTo(5);
    }

    @Test
    void valuesDoNotAffectDepth() {
        assertThat(Solution.minDepth(tree(-5, 0, 0, -1, null, null, 9))).isEqualTo(3);
    }

    @Test
    void deepSkewedTreeDoesNotOverflowStack() {
        Solution.TreeNode root = new Solution.TreeNode(0);
        Solution.TreeNode cur = root;
        for (int i = 1; i < 50_000; i++) {
            cur.left = new Solution.TreeNode(i);
            cur = cur.left;
        }
        assertThat(Solution.minDepth(root)).isEqualTo(50_000);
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
