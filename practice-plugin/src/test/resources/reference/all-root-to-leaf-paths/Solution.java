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
        if (root != null) walk(root, new StringBuilder(), out);
        return out;
    }

    private static void walk(TreeNode n, StringBuilder path, List<String> out) {
        int mark = path.length();
        if (mark > 0) path.append("->");
        path.append(n.value);
        if (n.left == null && n.right == null) {
            out.add(path.toString());
        } else {
            if (n.left != null) walk(n.left, path, out);
            if (n.right != null) walk(n.right, path, out);
        }
        path.setLength(mark);
    }
}
