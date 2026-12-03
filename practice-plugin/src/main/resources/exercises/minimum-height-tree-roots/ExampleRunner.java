package com.jinloes.practice;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE =
            "Input: <n> | [[u, v], ...], for example: 6 | [[3, 0], [3, 1], [3, 2], [3, 4], [5, 4]]";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        assertThat(Solution.findMinHeightRoots(4, new int[][]{{1, 0}, {1, 2}, {1, 3}}))
                .as("Example 1").containsExactly(1);
        assertThat(Solution.findMinHeightRoots(6, new int[][]{{3, 0}, {3, 1}, {3, 2}, {3, 4}, {5, 4}}))
                .as("Example 2").containsExactly(3, 4);
        assertThat(Solution.findMinHeightRoots(1, new int[0][]))
                .as("Example 3").containsExactly(0);
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        String[] parts = input.split("\\|", -1);
        if (parts.length != 2) {
            System.out.println(USAGE);
            return;
        }
        try {
            int n = Integer.parseInt(parts[0].trim());
            String cleaned = parts[1].replace('[', ' ').replace(']', ' ').replace(',', ' ').trim();
            int[][] edges;
            if (cleaned.isEmpty()) {
                edges = new int[0][];
            } else {
                String[] tokens = cleaned.split("\\s+");
                if (tokens.length % 2 != 0) {
                    System.out.println(USAGE);
                    return;
                }
                edges = new int[tokens.length / 2][2];
                for (int i = 0; i < edges.length; i++) {
                    edges[i][0] = Integer.parseInt(tokens[2 * i]);
                    edges[i][1] = Integer.parseInt(tokens[2 * i + 1]);
                }
            }
            System.out.println("findMinHeightRoots(" + n + ") = " + Solution.findMinHeightRoots(n, edges));
        } catch (NumberFormatException exception) {
            System.out.println(USAGE);
        }
    }
}
