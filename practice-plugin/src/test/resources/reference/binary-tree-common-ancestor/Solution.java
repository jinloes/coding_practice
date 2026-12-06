package com.jinloes.practice;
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
    public static TreeNode lowestCommonAncestor(TreeNode root, TreeNode first, TreeNode second) {
        Search state = new Search();
        find(root, first, second, state);
        return state.foundFirst && state.foundSecond ? state.ancestor : null;
    }

    private static int find(TreeNode node, TreeNode first, TreeNode second, Search state) {
        if (node == null || state.ancestor != null) {
            return 0;
        }
        int mask = find(node.left, first, second, state) | find(node.right, first, second, state);
        if (node == first) {
            mask |= 1;
            state.foundFirst = true;
        }
        if (node == second) {
            mask |= 2;
            state.foundSecond = true;
        }
        if (mask == 3 && state.ancestor == null) {
            state.ancestor = node;
        }
        return mask;
    }

    private static final class Search {
        TreeNode ancestor;
        boolean foundFirst;
        boolean foundSecond;
    }
}
