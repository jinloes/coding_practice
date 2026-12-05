package com.jinloes.practice;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE =
            "Input: the array values, then the number of steps, for example: [1, 2, 3, 4, 5, 6, 7] 3";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        int[] first = {1, 2, 3, 4, 5, 6, 7};
        Solution.rotate(first, 3);
        assertThat(first).as("Example 1: rotate([1, 2, 3, 4, 5, 6, 7], 3)")
                .isEqualTo(new int[]{5, 6, 7, 1, 2, 3, 4});
        int[] second = {-1, -100, 3, 99};
        Solution.rotate(second, 2);
        assertThat(second).as("Example 2: rotate([-1, -100, 3, 99], 2)")
                .isEqualTo(new int[]{3, 99, -1, -100});
        int[] third = {1, 2};
        Solution.rotate(third, 5);
        assertThat(third).as("Example 3: rotate([1, 2], 5)").isEqualTo(new int[]{2, 1});
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        int[] numbers;
        int steps;
        try {
            int close = input.lastIndexOf(']');
            if (close < 0) {
                throw new IllegalArgumentException("missing ]");
            }
            numbers = parseInts(input.substring(0, close + 1));
            steps = Integer.parseInt(input.substring(close + 1).replace(',', ' ').trim());
        } catch (IllegalArgumentException exception) {
            System.out.println("Could not read \"" + input + "\". " + USAGE);
            return;
        }
        int[] copy = numbers.clone();
        Solution.rotate(copy, steps);
        System.out.println("rotate(" + Arrays.toString(numbers) + ", " + steps + ") = "
                + Arrays.toString(copy));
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
