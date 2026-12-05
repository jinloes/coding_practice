package com.jinloes.practice;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE =
            "Input: target followed by the distinct numbers, separated by spaces, for example: 4 1 2 3";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        assertThat(Solution.countOrdered(new int[] {1, 2, 3}, 4)).as("countOrdered([1, 2, 3], 4)").isEqualTo(7L);
        assertThat(Solution.countOrdered(new int[] {2}, 3)).as("countOrdered([2], 3)").isEqualTo(0L);
        assertThat(Solution.countOrdered(new int[] {5}, 0)).as("countOrdered([5], 0)").isEqualTo(1L);
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        String[] args = input.isEmpty() ? new String[0] : input.split("\\s+");
        String[] tokens = input.split("\\s+");
        try {
            if (tokens.length < 2) {
                throw new IllegalArgumentException("need target and at least one number");
            }
            int target = Integer.parseInt(tokens[0]);
            int[] numbers = new int[tokens.length - 1];
            for (int i = 1; i < tokens.length; i++) {
                numbers[i - 1] = Integer.parseInt(tokens[i]);
            }
            System.out.println("countOrdered(" + Arrays.toString(numbers) + ", " + target + ") = "
                    + Solution.countOrdered(numbers, target));
        } catch (IllegalArgumentException e) {
            System.out.println("Could not read \"" + input + "\". " + USAGE);
        }
    }
}
