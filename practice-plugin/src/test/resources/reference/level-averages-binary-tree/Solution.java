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
    public static List<Double> levelAverages(TreeNode root) {
        List<Double> out = new ArrayList<>();
        if (root == null) return out;
        Deque<TreeNode> queue = new ArrayDeque<>();
        queue.add(root);
        while (!queue.isEmpty()) {
            int size = queue.size();
            long sum = 0;
            for (int i = 0; i < size; i++) {
                TreeNode n = queue.poll();
                sum += n.value;
                if (n.left != null) queue.add(n.left);
                if (n.right != null) queue.add(n.right);
            }
            out.add((double) sum / size);
        }
        return out;
    }
}
