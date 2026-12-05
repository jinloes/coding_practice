package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void nearestLeafIsOnTheLeft() {
        assertThat(Solution.minDepth(tree(3, 9, 20, null, null, 15, 7))).isEqualTo(2);
    }

    @Test
    void singleChildNodeIsNotALeaf() {
        assertThat(Solution.minDepth(tree(2, null, 3, null, 4))).isEqualTo(3);
    }

    @Test
    void nullRootIsZero() {
        assertThat(Solution.minDepth(null)).isZero();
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
