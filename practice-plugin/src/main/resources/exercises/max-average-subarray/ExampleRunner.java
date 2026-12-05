package com.jinloes.practice;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

public final class ExampleRunner {
    private static final String USAGE =
            "Input: the array values, then k, for example: [1, 12, -5, -6, 50, 3] 4";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        assertThat(Solution.maxAverage(new int[]{1, 12, -5, -6, 50, 3}, 4))
                .as("Example 1: maxAverage([1, 12, -5, -6, 50, 3], 4)").isCloseTo(12.75, within(1e-9));
        assertThat(Solution.maxAverage(new int[]{5}, 1))
                .as("Example 2: maxAverage([5], 1)").isCloseTo(5.0, within(1e-9));
        assertThat(Solution.maxAverage(new int[]{-1, -2, -3}, 2))
                .as("Example 3: maxAverage([-1, -2, -3], 2)").isCloseTo(-1.5, within(1e-9));
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        int[] numbers;
        int k;
        double result;
        try {
            int close = input.lastIndexOf(']');
            if (close < 0) {
                throw new IllegalArgumentException("missing ]");
            }
            numbers = parseInts(input.substring(0, close + 1));
            k = Integer.parseInt(input.substring(close + 1).trim());
            result = Solution.maxAverage(numbers.clone(), k);
        } catch (IllegalArgumentException exception) {
            System.out.println("Could not read \"" + input + "\". " + USAGE);
            return;
        }
        System.out.println("maxAverage(" + Arrays.toString(numbers) + ", " + k + ") = " + result);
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
