package com.jinloes.practice;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE =
            "Input: the rotated values followed by the target, for example: [2, 5, 6, 0, 0, 1, 2] 0";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        assertThat(Solution.contains(new int[] {2, 5, 6, 0, 0, 1, 2}, 0))
                .as("Example 1: contains([2, 5, 6, 0, 0, 1, 2], 0)").isTrue();
        assertThat(Solution.contains(new int[] {2, 5, 6, 0, 0, 1, 2}, 3))
                .as("Example 2: contains([2, 5, 6, 0, 0, 1, 2], 3)").isFalse();
        assertThat(Solution.contains(new int[] {1, 0, 1, 1, 1}, 0))
                .as("Example 3: contains([1, 0, 1, 1, 1], 0)").isTrue();
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        try {
            int[] values = parseInts(input.replace('[', ' ').replace(']', ' ').replace(',', ' '));
            if (values.length < 1) {
                System.out.println("Expected values followed by a target. " + USAGE);
                return;
            }
            int target = values[values.length - 1];
            int[] numbers = java.util.Arrays.copyOf(values, values.length - 1);
            System.out.println("contains(" + java.util.Arrays.toString(numbers) + ", " + target + ") = "
                    + Solution.contains(numbers, target));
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
