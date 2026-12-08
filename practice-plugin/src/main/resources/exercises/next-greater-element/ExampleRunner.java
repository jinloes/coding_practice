package com.jinloes.practice;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE = "Input: comma-separated integers, for example: 4,5,2,10,8";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        Solution solution = new Solution();
        assertThat(solution.nextGreater(new int[]{4, 5, 2, 10, 8}))
                .as("Example 1: [4, 5, 2, 10, 8]").containsExactly(5, 10, 10, -1, -1);
        assertThat(solution.nextGreater(new int[]{3, 3, 2, 1}))
                .as("Example 2: [3, 3, 2, 1]").containsExactly(-1, -1, -1, -1);
        assertThat(solution.nextGreater(new int[]{-5, -2, -3, 0}))
                .as("Example 3: [-5, -2, -3, 0]").containsExactly(-2, 0, 0, -1);
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        int[] values;
        int[] result;
        try {
            String cleaned = input.replace('[', ' ').replace(']', ' ').trim();
            if (cleaned.isEmpty()) {
                values = new int[0];
            } else {
                String[] tokens = cleaned.split("[,\\s]+");
                values = new int[tokens.length];
                for (int i = 0; i < tokens.length; i++) {
                    values[i] = Integer.parseInt(tokens[i]);
                }
            }
            result = new Solution().nextGreater(values.clone());
        } catch (IllegalArgumentException exception) {
            System.out.println("Could not read \"" + input + "\". " + USAGE);
            return;
        }
        System.out.println("nextGreater(" + Arrays.toString(values) + ") = " + Arrays.toString(result));
    }
}
