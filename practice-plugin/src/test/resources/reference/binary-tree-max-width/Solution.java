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
    public static long maxWidth(TreeNode root) {
        if (root == null) return 0;
        long best = 0;
        Deque<TreeNode> nodes = new ArrayDeque<>();
        Deque<Long> slots = new ArrayDeque<>();
        nodes.add(root);
        slots.add(0L);
        while (!nodes.isEmpty()) {
            int size = nodes.size();
            long base = slots.peekFirst();
            long first = 0;
            long last = 0;
            for (int i = 0; i < size; i++) {
                TreeNode n = nodes.poll();
                long slot = slots.poll() - base;
                if (i == 0) first = slot;
                last = slot;
                if (n.left != null) { nodes.add(n.left); slots.add(2 * slot); }
                if (n.right != null) { nodes.add(n.right); slots.add(2 * slot + 1); }
            }
            best = Math.max(best, last - first + 1);
        }
        return best;
    }
}
