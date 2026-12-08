package com.jinloes.practice;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE =
            "Input: [weights] | [values] | capacity, for example: [1,3,4,5] | [1,4,5,7] | 7";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        Solution solution = new Solution();
        assertThat(solution.maxValue(new int[]{2, 3, 4, 5}, new int[]{3, 4, 5, 8}, 5))
                .as("Example 1").isEqualTo(8L);
        assertThat(solution.maxValue(new int[]{1, 3, 4, 5}, new int[]{1, 4, 5, 7}, 7))
                .as("Example 2").isEqualTo(9L);
        assertThat(solution.maxValue(new int[]{4, 5}, new int[]{10, 20}, 3))
                .as("Example 3").isEqualTo(0L);
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        int[] weights;
        int[] values;
        int capacity;
        long result;
        try {
            String[] parts = input.split("\\|", -1);
            if (parts.length != 3) {
                throw new IllegalArgumentException("expected 3 sections");
            }
            weights = parseInts(parts[0].trim());
            values = parseInts(parts[1].trim());
            capacity = Integer.parseInt(parts[2].trim());
            result = new Solution().maxValue(weights.clone(), values.clone(), capacity);
        } catch (IllegalArgumentException exception) {
            System.out.println("Could not read \"" + input + "\". " + USAGE);
            return;
        }
        System.out.println("maxValue(" + Arrays.toString(weights) + ", " + Arrays.toString(values)
                + ", " + capacity + ") = " + result);
    }

    private static int[] parseInts(String text) {
        String cleaned = text.replace('[', ' ').replace(']', ' ').replace(',', ' ').trim();
        if (cleaned.isEmpty()) {
            return new int[0];
        }
        String[] tokens = cleaned.split("\\s+");
        int[] result = new int[tokens.length];
        for (int i = 0; i < tokens.length; i++) {
            result[i] = Integer.parseInt(tokens[i]);
        }
        return result;
    }
}
