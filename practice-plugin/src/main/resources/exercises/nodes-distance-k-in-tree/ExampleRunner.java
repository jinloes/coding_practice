package com.jinloes.practice;
import java.util.*;
import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE = "Input: targetValue and distance followed by the tree in level order with null for missing children, for example: 5 2 [1, 2, 3, 4, 5, null, 6]";

    private ExampleRunner() {}

    public static void main(String[] args) {
        if (args.length > 0) { runInput(String.join(" ", args).trim()); return; }
        {
            assertThat(Solution.nodesAtDistance(tree(1, 2, 3, 4, 5, null, 6), 5, 2)).containsExactly(1, 4);
        }
        {
            assertThat(Solution.nodesAtDistance(tree(7), 7, 0)).containsExactly(7);
        }
        {
            assertThat(Solution.nodesAtDistance(tree(1, 2), 9, 1)).isEmpty();
        }
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        try {
            String[] p = input.split("\\s+", 3);
            System.out.println("nodesAtDistance = " + Solution.nodesAtDistance(parseTree(p.length < 3 ? "" : p[2]), Integer.parseInt(p[0]), Integer.parseInt(p[1])));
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
