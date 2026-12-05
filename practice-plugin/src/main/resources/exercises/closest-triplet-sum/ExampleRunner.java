package com.jinloes.practice;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE =
            "Input: the array values, then the target, for example: [-1, 2, 1, -4] 1";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        assertThat(Solution.closestTripletSum(new int[]{-1, 2, 1, -4}, 1))
                .as("Example 1: closestTripletSum([-1, 2, 1, -4], 1)").isEqualTo(2);
        assertThat(Solution.closestTripletSum(new int[]{0, 0, 0}, 1))
                .as("Example 2: closestTripletSum([0, 0, 0], 1)").isEqualTo(0);
        assertThat(Solution.closestTripletSum(new int[]{1, 1, 3, 3}, 6))
                .as("Example 3: closestTripletSum([1, 1, 3, 3], 6)").isEqualTo(5);
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        int[] numbers;
        int target;
        try {
            int close = input.indexOf(']');
            numbers = parseInts(input.substring(0, close + 1));
            target = Integer.parseInt(input.substring(close + 1).trim());
            System.out.println("closestTripletSum(" + Arrays.toString(numbers) + ", " + target + ") = "
                    + Solution.closestTripletSum(numbers.clone(), target));
        } catch (IllegalArgumentException | IndexOutOfBoundsException exception) {
            System.out.println("Could not read \"" + input + "\". " + USAGE);
        }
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
