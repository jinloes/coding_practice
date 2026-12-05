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
        if (a == null) return b;
        if (b == null) return a;
        a.value += b.value;
        a.left = mergeTrees(a.left, b.left);
        a.right = mergeTrees(a.right, b.right);
        return a;
    }
}
