package com.jinloes.practice;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE = "Input: integers separated by spaces, for example: 1 3 5 4 7";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        assertThat(Solution.countLongest(new int[] {1, 3, 5, 4, 7})).as("countLongest([1, 3, 5, 4, 7])").isEqualTo(2L);
        assertThat(Solution.countLongest(new int[] {2, 2, 2, 2, 2})).as("countLongest([2, 2, 2, 2, 2])").isEqualTo(5L);
        assertThat(Solution.countLongest(new int[] {1, 2, 4, 3, 5, 4, 7, 2}))
                .as("countLongest([1, 2, 4, 3, 5, 4, 7, 2])").isEqualTo(3L);
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        String[] args = input.isEmpty() ? new String[0] : input.split("\\s+");
        try {
            int[] numbers = Arrays.stream(input.split("\\s+")).mapToInt(Integer::parseInt).toArray();
            System.out.println("countLongest(" + Arrays.toString(numbers) + ") = " + Solution.countLongest(numbers));
        } catch (IllegalArgumentException e) {
            System.out.println("Could not read \"" + input + "\". " + USAGE);
        }
    }
}
