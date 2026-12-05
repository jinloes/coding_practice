package com.jinloes.practice;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE =
            "Input: the heights, for example: [1, 3, 5, 4, 2]";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        assertThat(Solution.peakIndex(new int[] {1, 3, 5, 4, 2}))
                .as("Example 1: peakIndex([1, 3, 5, 4, 2])").isEqualTo(2);
        assertThat(Solution.peakIndex(new int[] {0, 10, 5, 2}))
                .as("Example 2: peakIndex([0, 10, 5, 2])").isEqualTo(1);
        assertThat(Solution.peakIndex(new int[] {3, 4, 5, 1}))
                .as("Example 3: peakIndex([3, 4, 5, 1])").isEqualTo(2);
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        try {
            int[] heights = parseInts(input.replace('[', ' ').replace(']', ' ').replace(',', ' '));
            if (heights.length < 3) {
                System.out.println("Expected at least three heights. " + USAGE);
                return;
            }
            System.out.println("peakIndex(" + java.util.Arrays.toString(heights) + ") = "
                    + Solution.peakIndex(heights));
        } catch (NumberFormatException e) {
            System.out.println("Could not parse integers. " + USAGE);
        }
    }

    private static int[] parseInts(String text) {
        String trimmed = text.trim();
        if (trimmed.isEmpty()) {
            return new int[0];
        }
        String[] parts = trimmed.split("\\s+");
        int[] result = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            result[i] = Integer.parseInt(parts[i]);
        }
        return result;
    }
}
