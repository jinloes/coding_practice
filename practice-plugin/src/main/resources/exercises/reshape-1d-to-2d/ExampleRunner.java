package com.jinloes.practice;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE =
            "Input: the array values, then rows and cols, for example: [1, 2, 3, 4, 5, 6] 2 3";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        assertThat(Solution.reshape(new int[]{1, 2, 3, 4, 5, 6}, 2, 3))
                .as("Example 1: reshape([1, 2, 3, 4, 5, 6], 2, 3)")
                .isDeepEqualTo(new int[][]{{1, 2, 3}, {4, 5, 6}});
        assertThat(Solution.reshape(new int[]{1, 2, 3}, 1, 3))
                .as("Example 2: reshape([1, 2, 3], 1, 3)")
                .isDeepEqualTo(new int[][]{{1, 2, 3}});
        assertThat(Solution.reshape(new int[]{1, 2, 3, 4}, 3, 2))
                .as("Example 3: reshape([1, 2, 3, 4], 3, 2)")
                .isDeepEqualTo(new int[0][0]);
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        int[] values;
        int rows;
        int cols;
        int[][] result;
        try {
            int close = input.lastIndexOf(']');
            if (close < 0) {
                throw new IllegalArgumentException("missing ]");
            }
            values = parseInts(input.substring(0, close + 1));
            int[] dims = parseInts(input.substring(close + 1));
            if (dims.length != 2) {
                throw new IllegalArgumentException("need rows and cols");
            }
            rows = dims[0];
            cols = dims[1];
            result = Solution.reshape(values, rows, cols);
        } catch (IllegalArgumentException exception) {
            System.out.println("Could not read \"" + input + "\". " + USAGE);
            return;
        }
        System.out.println("reshape(" + Arrays.toString(values) + ", " + rows + ", " + cols + ") = "
                + Arrays.deepToString(result));
    }

    private static int[] parseInts(String text) {
        String cleaned = text.replace('[', ' ').replace(']', ' ').replace(',', ' ').trim();
        if (cleaned.isEmpty()) {
            return new int[0];
        }
        String[] tokens = cleaned.split("\\s+");
        int[] values = new int[tokens.length];
        for (int i = 0; i < tokens.length; i++) {
            values[i] = Integer.parseInt(tokens[i]);
        }
        return values;
    }
}
