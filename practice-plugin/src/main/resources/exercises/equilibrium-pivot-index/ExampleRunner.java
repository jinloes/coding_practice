package com.jinloes.practice;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE = "Input: comma-separated integers, for example: 1,7,3,6,5,6";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        Solution solution = new Solution();
        assertThat(solution.pivotIndex(new int[]{1, 7, 3, 6, 5, 6}))
                .as("Example 1: [1, 7, 3, 6, 5, 6]").isEqualTo(3);
        assertThat(solution.pivotIndex(new int[]{2, 1, -1}))
                .as("Example 2: [2, 1, -1]").isEqualTo(0);
        assertThat(solution.pivotIndex(new int[]{1, 2, 3}))
                .as("Example 3: [1, 2, 3]").isEqualTo(-1);
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        int[] numbers;
        int result;
        try {
            String cleaned = input.replace('[', ' ').replace(']', ' ').trim();
            if (cleaned.isEmpty()) {
                numbers = new int[0];
            } else {
                String[] tokens = cleaned.split("[,\\s]+");
                numbers = new int[tokens.length];
                for (int i = 0; i < tokens.length; i++) {
                    numbers[i] = Integer.parseInt(tokens[i]);
                }
            }
            result = new Solution().pivotIndex(numbers.clone());
        } catch (IllegalArgumentException exception) {
            System.out.println("Could not read \"" + input + "\". " + USAGE);
            return;
        }
        System.out.println("pivotIndex(" + Arrays.toString(numbers) + ") = " + result);
    }
}
