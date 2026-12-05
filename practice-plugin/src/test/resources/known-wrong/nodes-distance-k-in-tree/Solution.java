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
    public static List<Integer> nodesAtDistance(TreeNode root, int targetValue, int distance) {
        if (distance < 0) throw new IllegalArgumentException("distance must be non-negative");
        List<Integer> out = new ArrayList<>();
        TreeNode target = find(root, targetValue);
        if (target != null) collect(target, distance, out);
        Collections.sort(out);
        return out;
    }

    private static TreeNode find(TreeNode n, int value) {
        if (n == null) return null;
        if (n.value == value) return n;
        TreeNode left = find(n.left, value);
        return left != null ? left : find(n.right, value);
    }

    private static void collect(TreeNode n, int remaining, List<Integer> out) {
        if (n == null) return;
        if (remaining == 0) { out.add(n.value); return; }
        collect(n.left, remaining - 1, out);
        collect(n.right, remaining - 1, out);
    }
}
