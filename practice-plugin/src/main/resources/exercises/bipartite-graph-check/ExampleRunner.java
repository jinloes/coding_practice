package com.jinloes.practice;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE = "Input: nodeCount | u-v,u-v, for example: 4 | 0-1,1-2,2-3,3-0";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        Solution solution = new Solution();
        assertThat(solution.isBipartite(4, new int[][]{{0, 1}, {1, 2}, {2, 3}, {3, 0}}))
                .as("Example 1: even 4-cycle").isTrue();
        assertThat(solution.isBipartite(3, new int[][]{{0, 1}, {1, 2}, {2, 0}}))
                .as("Example 2: odd 3-cycle").isFalse();
        assertThat(solution.isBipartite(5, new int[][]{{0, 1}, {2, 3}, {3, 4}, {4, 2}}))
                .as("Example 3: disconnected odd cycle").isFalse();
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        int nodeCount;
        int[][] edges;
        boolean result;
        try {
            String[] parts = input.split("\\|", -1);
            if (parts.length != 2) {
                throw new IllegalArgumentException("expected nodeCount | edges");
            }
            nodeCount = Integer.parseInt(parts[0].trim());
            edges = parseEdges(parts[1].trim());
            result = new Solution().isBipartite(nodeCount, edges);
        } catch (IllegalArgumentException exception) {
            System.out.println("Could not read \"" + input + "\". " + USAGE);
            return;
        }
        System.out.println("isBipartite(" + nodeCount + ", " + edges.length + " edges) = " + result);
    }

    private static int[][] parseEdges(String text) {
        if (text.isEmpty() || text.equals("[]")) {
            return new int[0][];
        }
        List<int[]> list = new ArrayList<>();
        for (String pair : text.split(",")) {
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
