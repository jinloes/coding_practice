package com.jinloes.practice;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE =
            "Input: k followed by the numbers, separated by spaces, for example: 4 4 3 2 3 5 2 1";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        assertThat(Solution.canPartition(new int[] {4, 3, 2, 3, 5, 2, 1}, 4))
                .as("canPartition([4, 3, 2, 3, 5, 2, 1], 4)").isTrue();
        assertThat(Solution.canPartition(new int[] {1, 2, 3, 4}, 3))
                .as("canPartition([1, 2, 3, 4], 3)").isFalse();
        assertThat(Solution.canPartition(new int[] {7}, 1)).as("canPartition([7], 1)").isTrue();
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        String[] args = input.isEmpty() ? new String[0] : input.split("\\s+");
        String[] tokens = input.split("\\s+");
        try {
            if (tokens.length < 2) {
                throw new IllegalArgumentException("need k and at least one number");
            }
            int k = Integer.parseInt(tokens[0]);
            int[] numbers = new int[tokens.length - 1];
            for (int i = 1; i < tokens.length; i++) {
                numbers[i - 1] = Integer.parseInt(tokens[i]);
            }
            System.out.println("canPartition(" + Arrays.toString(numbers) + ", " + k + ") = "
                    + Solution.canPartition(numbers, k));
        } catch (IllegalArgumentException e) {
            System.out.println("Could not read \"" + input + "\". " + USAGE);
        }
    }
}
