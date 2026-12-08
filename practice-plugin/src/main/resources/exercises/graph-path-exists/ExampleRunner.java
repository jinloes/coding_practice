package com.jinloes.practice;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE =
            "Input: nodeCount | u-v,u-v | source | target, for example: 5 | 0-1,1-2,2-3,3-4 | 0 | 4";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        Solution solution = new Solution();
        assertThat(solution.hasPath(5, new int[][]{{0, 1}, {1, 2}, {2, 3}, {3, 4}}, 0, 4))
                .as("Example 1: connected chain").isTrue();
        assertThat(solution.hasPath(5, new int[][]{{0, 1}, {1, 2}, {3, 4}}, 0, 4))
                .as("Example 2: disconnected components").isFalse();
        assertThat(solution.hasPath(3, new int[0][], 1, 1))
                .as("Example 3: source equals target").isTrue();
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        int nodeCount;
        int[][] edges;
        int source;
        int target;
        boolean result;
        try {
            String[] parts = input.split("\\|", -1);
            if (parts.length != 4) {
                throw new IllegalArgumentException("expected 4 sections");
            }
            nodeCount = Integer.parseInt(parts[0].trim());
            edges = parseEdges(parts[1].trim());
            source = Integer.parseInt(parts[2].trim());
            target = Integer.parseInt(parts[3].trim());
            result = new Solution().hasPath(nodeCount, edges, source, target);
        } catch (IllegalArgumentException exception) {
            System.out.println("Could not read \"" + input + "\". " + USAGE);
            return;
        }
        System.out.println("hasPath(" + nodeCount + ", " + edges.length + " edges, "
                + source + " -> " + target + ") = " + result);
    }

    private static int[][] parseEdges(String text) {
        if (text.isEmpty() || text.equals("[]")) {
            return new int[0][];
        }
        String[] pairs = text.split(",");
        List<int[]> list = new ArrayList<>();
        for (String pair : pairs) {
            String trimmed = pair.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            String[] ends = trimmed.split("-");
            if (ends.length != 2) {
                throw new IllegalArgumentException("bad edge: " + trimmed);
            }
            list.add(new int[]{Integer.parseInt(ends[0].trim()), Integer.parseInt(ends[1].trim())});
        }
        return list.toArray(new int[0][]);
    }
}
