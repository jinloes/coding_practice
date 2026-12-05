package com.jinloes.practice;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE =
            "Input: the values, for example: [1, 2, 1, 3, 5, 6, 4]";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        assertThat(Solution.findPeak(new int[] {1, 2, 1, 3, 5, 6, 4}))
                .as("Example 1: findPeak([1, 2, 1, 3, 5, 6, 4])").isIn(1, 5);
        assertThat(Solution.findPeak(new int[] {7, 3, 1}))
                .as("Example 2: findPeak([7, 3, 1])").isEqualTo(0);
        assertThat(Solution.findPeak(new int[] {2, 9}))
                .as("Example 3: findPeak([2, 9])").isEqualTo(1);
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        try {
            int[] numbers = parseInts(input.replace('[', ' ').replace(']', ' ').replace(',', ' '));
            if (numbers.length == 0) {
                System.out.println("Expected at least one value. " + USAGE);
                return;
            }
            System.out.println("findPeak(" + java.util.Arrays.toString(numbers) + ") = "
                    + Solution.findPeak(numbers));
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
