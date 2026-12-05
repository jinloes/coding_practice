package com.jinloes.practice;
import java.util.*;
import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE = "Input: two trees in level order with null for missing children, for example: [4, 1, 7] [2, null, 3]";

    private ExampleRunner() {}

    public static void main(String[] args) {
        if (args.length > 0) { runInput(String.join(" ", args).trim()); return; }
        {
            assertThat(levels(Solution.mergeTrees(tree(4, 1, 7), tree(2, null, 3)))).containsExactly(6, 1, 10);
        }
        {
            assertThat(levels(Solution.mergeTrees(null, tree(5, 6)))).containsExactly(5, 6);
        }
        {
            assertThat(Solution.mergeTrees(null, null)).isNull();
        }
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        try {
            int split = input.indexOf(']');
            if (split < 0 || input.indexOf('[') < 0) throw new IllegalArgumentException("two trees required");
            String second = input.substring(split + 1).trim();
            if (!second.startsWith("[")) throw new IllegalArgumentException("two trees required");
            System.out.println("mergeTrees = " + levels(Solution.mergeTrees(parseTree(input.substring(0, split + 1)), parseTree(second))));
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

    private static List<Integer> levels(Solution.TreeNode root) {
        List<Integer> out = new ArrayList<>();
        LinkedList<Solution.TreeNode> q = new LinkedList<>();
        q.add(root);
        while (!q.isEmpty()) {
            Solution.TreeNode n = q.poll();
            if (n == null) { out.add(null); continue; }
            out.add(n.value);
            q.add(n.left);
            q.add(n.right);
        }
        while (!out.isEmpty() && out.get(out.size() - 1) == null) out.remove(out.size() - 1);
        return out;
    }
}
