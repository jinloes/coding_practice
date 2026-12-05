package com.jinloes.practice;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE =
            "Input: the array values, then left and right, for example: [-2, 0, 3, -5, 2, -1] 0 2";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        int[] numbers = {-2, 0, 3, -5, 2, -1};
        assertThat(new Solution(numbers.clone()).sumRange(0, 2))
                .as("Example 1: sumRange(0, 2)").isEqualTo(1L);
        assertThat(new Solution(numbers.clone()).sumRange(2, 5))
                .as("Example 2: sumRange(2, 5)").isEqualTo(-1L);
        assertThat(new Solution(numbers.clone()).sumRange(0, 5))
                .as("Example 3: sumRange(0, 5)").isEqualTo(-3L);
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        int[] numbers;
        int left;
        int right;
        long result;
        try {
            int close = input.lastIndexOf(']');
            if (close < 0) {
                throw new IllegalArgumentException("missing ]");
            }
            numbers = parseInts(input.substring(0, close + 1));
            int[] range = parseInts(input.substring(close + 1));
            if (range.length != 2) {
                throw new IllegalArgumentException("need left and right");
            }
            left = range[0];
            right = range[1];
            result = new Solution(numbers.clone()).sumRange(left, right);
        } catch (IllegalArgumentException exception) {
            System.out.println("Could not read \"" + input + "\". " + USAGE);
            return;
        }
        System.out.println("sumRange(" + Arrays.toString(numbers) + ", " + left + ", " + right + ") = "
                + result);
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
