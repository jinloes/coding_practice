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
    public static TreeNode buildMaxTree(int[] values) {
        if (values == null) return null;
        Deque<TreeNode> stack = new ArrayDeque<>();
        for (int v : values) {
            TreeNode node = new TreeNode(v);
            TreeNode lastPopped = null;
            while (!stack.isEmpty() && stack.peek().value < v) lastPopped = stack.pop();
            node.left = lastPopped;
            if (!stack.isEmpty()) stack.peek().right = node;
            stack.push(node);
        }
        return stack.peekLast();
    }
}
