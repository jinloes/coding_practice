package com.jinloes.practice;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE =
            "Input: the positive values followed by the limit, for example: [10, 5, 2, 6] 100";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        assertThat(Solution.countUnder(new int[]{10, 5, 2, 6}, 100))
                .as("Example 1: countUnder([10, 5, 2, 6], 100)").isEqualTo(8L);
        assertThat(Solution.countUnder(new int[]{1, 2, 3}, 0))
                .as("Example 2: countUnder([1, 2, 3], 0)").isEqualTo(0L);
        assertThat(Solution.countUnder(new int[]{1, 1, 1}, 2))
                .as("Example 3: countUnder([1, 1, 1], 2)").isEqualTo(6L);
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        int[] values;
        try {
            values = parseInts(input);
        } catch (NumberFormatException exception) {
            System.out.println("Could not read \"" + input + "\" as integers. " + USAGE);
            return;
        }
        if (values.length == 0) {
            System.out.println("No limit given. " + USAGE);
            return;
        }
        int limit = values[values.length - 1];
        int[] numbers = Arrays.copyOf(values, values.length - 1);
        for (int number : numbers) {
            if (number < 1) {
                System.out.println("Values must be positive. " + USAGE);
                return;
            }
        }
        System.out.println("countUnder(" + Arrays.toString(numbers) + ", " + limit + ") = "
                + Solution.countUnder(numbers, limit));
    }

    private static int[] parseInts(String input) {
        String cleaned = input.replace('[', ' ').replace(']', ' ').replace(',', ' ').trim();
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
