package com.jinloes.practice;
import java.util.*;
import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE = "Input: the tree in level order with null for missing children, for example: [1, 2, 3, null, 5]";

    private ExampleRunner() {}

    public static void main(String[] args) {
        if (args.length > 0) { runInput(String.join(" ", args).trim()); return; }
        {
            assertThat(Solution.rootToLeafPaths(tree(1, 2, 3, null, 5))).containsExactly("1->2->5", "1->3");
        }
        {
            assertThat(Solution.rootToLeafPaths(tree(7))).containsExactly("7");
        }
        {
            assertThat(Solution.rootToLeafPaths(null)).isEmpty();
        }
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        try {
            System.out.println("rootToLeafPaths = " + Solution.rootToLeafPaths(parseTree(input)));
        } catch (RuntimeException e) {
            System.out.println("Could not read input. " + USAGE);
        }
    }
    private static Solution.TreeNode tree(Integer... levels) {
        if (levels.length == 0 || levels[0] == null) return null;
        Solution.TreeNode root = new Solution.TreeNode(levels[0]);
        ArrayDeque<Solution.TreeNode> q = new ArrayDeque<>();
        q.add(root);
        int i = 1;
        while (!q.isEmpty() && i < levels.length) {
            Solution.TreeNode n = q.poll();
            if (levels[i] != null) { n.left = new Solution.TreeNode(levels[i]); q.add(n.left); }
            i++;
            if (i < levels.length && levels[i] != null) { n.right = new Solution.TreeNode(levels[i]); q.add(n.right); }
            i++;
        }
        return root;
    }

    private static Solution.TreeNode parseTree(String text) {
        String cleaned = text.replace('[', ' ').replace(']', ' ').replace(',', ' ').trim();
        if (cleaned.isEmpty()) return null;
        String[] tokens = cleaned.split("\\s+");
        Integer[] levels = new Integer[tokens.length];
        for (int i = 0; i < tokens.length; i++) levels[i] = tokens[i].equals("null") ? null : Integer.valueOf(tokens[i]);
        return tree(levels);
    }
}
