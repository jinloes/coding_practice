package com.jinloes.practice;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE =
            "Input: the sorted array values, for example: [-4, -1, 0, 3, 10]";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        assertThat(Solution.sortedSquares(new int[]{-4, -1, 0, 3, 10}))
                .as("Example 1: sortedSquares([-4, -1, 0, 3, 10])").isEqualTo(new int[]{0, 1, 9, 16, 100});
        assertThat(Solution.sortedSquares(new int[]{-7, -3, 2, 3, 11}))
                .as("Example 2: sortedSquares([-7, -3, 2, 3, 11])").isEqualTo(new int[]{4, 9, 9, 49, 121});
        assertThat(Solution.sortedSquares(new int[]{5}))
                .as("Example 3: sortedSquares([5])").isEqualTo(new int[]{25});
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        int[] numbers;
        try {
            numbers = parseInts(input);
        } catch (IllegalArgumentException exception) {
            System.out.println("Could not read \"" + input + "\". " + USAGE);
            return;
        }
        System.out.println("sortedSquares(" + Arrays.toString(numbers) + ") = "
                + Arrays.toString(Solution.sortedSquares(numbers.clone())));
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
