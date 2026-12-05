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
        Map<Long, Integer> seen = new HashMap<>();
        seen.put(0L, 1);
        return count(root, 0L, targetSum, seen);
    }

    private static int count(TreeNode n, long sum, long target, Map<Long, Integer> seen) {
        if (n == null) return 0;
        long cur = sum + n.value;
        int found = seen.getOrDefault(cur - target, 0);
        seen.merge(cur, 1, Integer::sum);
        found += count(n.left, cur, target, seen) + count(n.right, cur, target, seen);
        seen.merge(cur, -1, Integer::sum);
        return found;
    }
}
