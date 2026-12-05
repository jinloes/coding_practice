package com.jinloes.practice;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE =
            "Input: two interval lists separated by a space, for example: [[1,4],[6,9],[12,15]] [[2,3],[4,7],[8,13]]";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        assertThat(Solution.intersect(
                new int[][] {{1, 4}, {6, 9}, {12, 15}},
                new int[][] {{2, 3}, {4, 7}, {8, 13}}))
                .as("Example 1")
                .isDeepEqualTo(new int[][] {{2, 3}, {4, 4}, {6, 7}, {8, 9}, {12, 13}});
        assertThat(Solution.intersect(new int[][] {}, new int[][] {{1, 2}}))
                .as("Example 2").isDeepEqualTo(new int[][] {});
        assertThat(Solution.intersect(new int[][] {{1, 10}}, new int[][] {{2, 3}, {5, 6}, {9, 12}}))
                .as("Example 3").isDeepEqualTo(new int[][] {{2, 3}, {5, 6}, {9, 10}});
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        try {
            java.util.List<String> groups = topLevelGroups(input);
            if (groups.size() != 2) {
                System.out.println("Expected two interval lists. " + USAGE);
                return;
            }
            int[][] first = parseIntervals(groups.get(0));
            int[][] second = parseIntervals(groups.get(1));
            System.out.println("intersect = "
                    + java.util.Arrays.deepToString(Solution.intersect(first, second)));
        } catch (IllegalArgumentException e) {
            System.out.println("Could not parse intervals. " + USAGE);
        }
    }

    private static java.util.List<String> topLevelGroups(String text) {
        java.util.List<String> groups = new java.util.ArrayList<>();
        int depth = 0;
        int start = -1;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '[') {
                if (depth == 0) {
                    start = i;
                }
                depth++;
            } else if (c == ']') {
                depth--;
                if (depth < 0) {
                    throw new IllegalArgumentException("unbalanced");
                }
                if (depth == 0) {
                    groups.add(text.substring(start, i + 1));
                }
            }
        }
        if (depth != 0) {
            throw new IllegalArgumentException("unbalanced");
        }
        return groups;
    }

    private static int[][] parseIntervals(String group) {
        java.util.List<int[]> intervals = new java.util.ArrayList<>();
        String body = group.substring(1, group.length() - 1);
        int depth = 0;
        int start = -1;
        for (int i = 0; i < body.length(); i++) {
            char c = body.charAt(i);
            if (c == '[') {
                depth++;
                start = i + 1;
            } else if (c == ']') {
                depth--;
                String[] parts = body.substring(start, i).trim().split("\\s*,\\s*");
                if (parts.length != 2) {
                    throw new IllegalArgumentException("pair expected");
                }
                int lo = Integer.parseInt(parts[0].trim());
                int hi = Integer.parseInt(parts[1].trim());
                if (lo > hi) {
                    throw new IllegalArgumentException("start > end");
                }
                intervals.add(new int[] {lo, hi});
            }
        }
        return intervals.toArray(new int[0][]);
    }
}
