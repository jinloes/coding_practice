package com.jinloes.practice;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayDeque;
import org.junit.jupiter.api.Test;

class ExamplesTest {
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
    void example1() {
        Solution.TreeNode root = tree(5, 4, 8, 11, null, 13, 4, 7, 2, null, null, 5, 1);
        assertThat(Solution.pathSum(root, 22)).hasToString("[[5, 4, 11, 2], [5, 8, 4, 5]]");
    }

    @Test
    void example2() {
        assertThat(Solution.pathSum(tree(1, 2, 3), 5)).isEmpty();
    }

    @Test
    void example3() {
        assertThat(Solution.pathSum(tree(1, 2), 1)).isEmpty();
    }
}
