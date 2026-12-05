package com.jinloes.practice;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class Solution {
    public static class TreeNode {
        public int value;
        public TreeNode left;
        public TreeNode right;

        public TreeNode(int value) {
            this.value = value;
        }

        public TreeNode(int value, TreeNode left, TreeNode right) {
            this.value = value;
            this.left = left;
            this.right = right;
        }

        @Override
        public String toString() {
            return "TreeNode(value=" + value + ")";
        }
    }

    public static List<List<Integer>> pathSum(TreeNode root, long targetSum) {
        List<List<Integer>> result = new ArrayList<>();
        if (root == null) {
            return result;
        }
        // Iterative DFS so deep chains do not overflow the stack.
        List<Integer> path = new ArrayList<>();
        Deque<TreeNode> nodes = new ArrayDeque<>();
        Deque<Long> sums = new ArrayDeque<>();
        Deque<Integer> depths = new ArrayDeque<>();
        nodes.push(root);
        sums.push(0L);
        depths.push(0);
        while (!nodes.isEmpty()) {
            TreeNode node = nodes.pop();
            long sum = sums.pop() + node.value;
            int depth = depths.pop();
            while (path.size() > depth) {
                path.remove(path.size() - 1);
            }
            path.add(node.value);
            if (node.left == null && node.right == null) {
                if (sum == targetSum) {
                    result.add(new ArrayList<>(path));
                }
                continue;
            }
            if (node.right != null) {
                nodes.push(node.right);
                sums.push(sum);
                depths.push(depth + 1);
            }
            if (node.left != null) {
                nodes.push(node.left);
                sums.push(sum);
                depths.push(depth + 1);
            }
        }
        return result;
    }
}
