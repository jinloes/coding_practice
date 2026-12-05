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
        if (root == null) return out;
        Map<TreeNode, TreeNode> parent = new HashMap<>();
        TreeNode target = null;
        Deque<TreeNode> stack = new ArrayDeque<>();
        stack.push(root);
        while (!stack.isEmpty()) {
            TreeNode n = stack.pop();
            if (n.value == targetValue) target = n;
            if (n.left != null) { parent.put(n.left, n); stack.push(n.left); }
            if (n.right != null) { parent.put(n.right, n); stack.push(n.right); }
        }
        if (target == null) return out;
        Set<TreeNode> seen = new HashSet<>();
        seen.add(target);
        List<TreeNode> frontier = new ArrayList<>(List.of(target));
        for (int step = 0; step < distance && !frontier.isEmpty(); step++) {
            List<TreeNode> next = new ArrayList<>();
            for (TreeNode n : frontier) {
                for (TreeNode nb : new TreeNode[] {n.left, n.right, parent.get(n)}) {
                    if (nb != null && seen.add(nb)) next.add(nb);
                }
            }
            frontier = next;
        }
        for (TreeNode n : frontier) out.add(n.value);
        Collections.sort(out);
        return out;
    }
}
