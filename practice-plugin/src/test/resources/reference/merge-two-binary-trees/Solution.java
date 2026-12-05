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
    public static TreeNode mergeTrees(TreeNode a, TreeNode b) {
        if (a == null) return copy(b);
        if (b == null) return copy(a);
        return new TreeNode(a.value + b.value, mergeTrees(a.left, b.left), mergeTrees(a.right, b.right));
    }

    private static TreeNode copy(TreeNode n) {
        return n == null ? null : new TreeNode(n.value, copy(n.left), copy(n.right));
    }
}
