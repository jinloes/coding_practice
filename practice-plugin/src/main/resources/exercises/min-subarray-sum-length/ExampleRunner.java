package com.jinloes.practice;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE =
            "Input: the target, then the array values, for example: 7 [2, 3, 1, 2, 4, 3]";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        assertThat(Solution.minSubArrayLen(7, new int[]{2, 3, 1, 2, 4, 3}))
                .as("Example 1: minSubArrayLen(7, [2, 3, 1, 2, 4, 3])").isEqualTo(2);
        assertThat(Solution.minSubArrayLen(4, new int[]{1, 4, 4}))
                .as("Example 2: minSubArrayLen(4, [1, 4, 4])").isEqualTo(1);
        assertThat(Solution.minSubArrayLen(11, new int[]{1, 1, 1, 1}))
                .as("Example 3: minSubArrayLen(11, [1, 1, 1, 1])").isEqualTo(0);
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        int target;
        int[] numbers;
        int result;
        try {
            int open = input.indexOf('[');
            if (open < 0) {
                throw new IllegalArgumentException("missing [");
            }
            target = Integer.parseInt(input.substring(0, open).trim());
            numbers = parseInts(input.substring(open));
            result = Solution.minSubArrayLen(target, numbers.clone());
        } catch (IllegalArgumentException exception) {
            System.out.println("Could not read \"" + input + "\". " + USAGE);
            return;
        }
        System.out.println("minSubArrayLen(" + target + ", " + Arrays.toString(numbers) + ") = " + result);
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
