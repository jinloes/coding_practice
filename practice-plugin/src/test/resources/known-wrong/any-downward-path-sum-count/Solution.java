package com.jinloes.practice;
import java.util.*;

public class Solution {
    public static class TreeNode {
        public int value; public TreeNode left; public TreeNode right;
        public TreeNode(int value) { this.value = value; }
        public TreeNode(int value, TreeNode left, TreeNode right) { this.value = value; this.left = left; this.right = right; }

        @Override
        public String toString() {
            return "TreeNode(value=" + value + ")";
        }
    }
    public static int countPaths(TreeNode root, long targetSum) {
        return fromRoot(root, targetSum);
    }

    private static int fromRoot(TreeNode n, long remaining) {
        if (n == null) return 0;
        long left = remaining - n.value;
        return (left == 0 ? 1 : 0) + fromRoot(n.left, left) + fromRoot(n.right, left);
    }
}
