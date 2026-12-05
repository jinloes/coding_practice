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
    public static TreeNode buildMaxTree(int[] values) {
        if (values == null || values.length == 0) return null;
        TreeNode root = new TreeNode(values[0]);
        for (int i = 1; i < values.length; i++) insert(root, values[i]);
        return root;
    }

    private static void insert(TreeNode n, int v) {
        if (v < n.value) {
            if (n.left == null) n.left = new TreeNode(v); else insert(n.left, v);
        } else {
            if (n.right == null) n.right = new TreeNode(v); else insert(n.right, v);
        }
    }
}
