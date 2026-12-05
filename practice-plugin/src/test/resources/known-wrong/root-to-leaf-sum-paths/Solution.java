package com.jinloes.practice;

import java.util.ArrayList;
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

    // Wrong: accumulates in an int, so large values overflow.
    public static List<List<Integer>> pathSum(TreeNode root, long targetSum) {
        List<List<Integer>> result = new ArrayList<>();
        walk(root, 0, targetSum, new ArrayList<>(), result);
        return result;
    }

    private static void walk(TreeNode node, int sum, long target, List<Integer> path, List<List<Integer>> result) {
        if (node == null) {
            return;
        }
        int next = sum + node.value;
        path.add(node.value);
        if (node.left == null && node.right == null && next == target) {
            result.add(new ArrayList<>(path));
        }
        walk(node.left, next, target, path, result);
        walk(node.right, next, target, path, result);
        path.remove(path.size() - 1);
    }
}
