package com.jinloes.practice;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE =
            "Input: the tree in level order with null for missing children, then the target sum, for example: [5, 4, 8, 11, null, 13, 4, 7, 2, null, null, 5, 1] 22";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        assertThat(Solution.pathSum(tree(5, 4, 8, 11, null, 13, 4, 7, 2, null, null, 5, 1), 22))
                .as("Example 1").hasToString("[[5, 4, 11, 2], [5, 8, 4, 5]]");
        assertThat(Solution.pathSum(tree(1, 2, 3), 5)).as("Example 2").isEmpty();
        assertThat(Solution.pathSum(tree(1, 2), 1)).as("Example 3").isEmpty();
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        Solution.TreeNode root;
        long target;
        try {
            int close = input.lastIndexOf(']');
            if (close < 0) {
                throw new NumberFormatException("missing ]");
            }
            root = parseTree(input.substring(0, close + 1));
            target = Long.parseLong(input.substring(close + 1).replace(',', ' ').trim());
        } catch (NumberFormatException exception) {
            System.out.println("Could not read \"" + input + "\" as a tree and target sum. " + USAGE);
            return;
        }
        System.out.println("pathSum(" + shape(root) + ", " + target + ") = " + Solution.pathSum(root, target));
    }

    private static Solution.TreeNode tree(Integer... levels) {
        if (levels.length == 0 || levels[0] == null) {
            return null;
        }
        Solution.TreeNode root = new Solution.TreeNode(levels[0]);
        java.util.ArrayDeque<Solution.TreeNode> queue = new java.util.ArrayDeque<>();
        queue.add(root);
        int index = 1;
        while (!queue.isEmpty() && index < levels.length) {
            Solution.TreeNode node = queue.poll();
            if (index < levels.length && levels[index] != null) {
                node.left = new Solution.TreeNode(levels[index]);
                queue.add(node.left);
            }
            index++;
            if (index < levels.length && levels[index] != null) {
                node.right = new Solution.TreeNode(levels[index]);
                queue.add(node.right);
            }
            index++;
        }
        return root;
    }

    private static String shape(Solution.TreeNode root) {
        if (root == null) {
            return "[]";
        }
        java.util.List<String> out = new java.util.ArrayList<>();
        java.util.LinkedList<Solution.TreeNode> queue = new java.util.LinkedList<>();
        queue.add(root);
        while (!queue.isEmpty() && out.size() < 100_000) {
            Solution.TreeNode node = queue.poll();
            if (node == null) {
                out.add("null");
            } else {
                out.add(String.valueOf(node.value));
                queue.add(node.left);
                queue.add(node.right);
            }
        }
        while (out.get(out.size() - 1).equals("null")) {
            out.remove(out.size() - 1);
        }
        return "[" + String.join(", ", out) + "]";
    }

    private static Solution.TreeNode parseTree(String text) {
        String cleaned = text.replace('[', ' ').replace(']', ' ').replace(',', ' ').trim();
        if (cleaned.isEmpty()) {
            return null;
        }
        String[] tokens = cleaned.split("\\s+");
        Integer[] levels = new Integer[tokens.length];
        for (int i = 0; i < tokens.length; i++) {
            levels[i] = tokens[i].equals("null") ? null : Integer.valueOf(tokens[i]);
        }
        return tree(levels);
    }
}
