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
    public static List<String> rootToLeafPaths(TreeNode root) {
        List<String> out = new ArrayList<>();
        if (root != null) walk(root, "", out);
        return out;
    }

    private static void walk(TreeNode n, String prefix, List<String> out) {
        String path = prefix.isEmpty() ? String.valueOf(n.value) : prefix + "->" + n.value;
        if (n.left == null || n.right == null) out.add(path);
        if (n.left != null) walk(n.left, path, out);
        if (n.right != null) walk(n.right, path, out);
    }
}
