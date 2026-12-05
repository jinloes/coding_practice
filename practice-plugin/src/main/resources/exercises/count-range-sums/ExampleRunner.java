package com.jinloes.practice;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE =
            "Input: lower and upper followed by the numbers, separated by spaces, for example: -2 2 -2 5 -1";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        assertThat(Solution.countRangeSums(new int[] {-2, 5, -1}, -2, 2))
                .as("countRangeSums([-2, 5, -1], -2, 2)").isEqualTo(3L);
        assertThat(Solution.countRangeSums(new int[] {0}, 0, 0)).as("countRangeSums([0], 0, 0)").isEqualTo(1L);
        assertThat(Solution.countRangeSums(new int[] {1, 2, 3}, 3, 5))
                .as("countRangeSums([1, 2, 3], 3, 5)").isEqualTo(3L);
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        String[] args = input.isEmpty() ? new String[0] : input.split("\\s+");
        try {
            String[] parts = input.split("\\s+");
            if (parts.length < 3) {
                throw new IllegalArgumentException("too few values");
            }
            long lower = Long.parseLong(parts[0]);
            long upper = Long.parseLong(parts[1]);
            int[] numbers = Arrays.stream(parts, 2, parts.length).mapToInt(Integer::parseInt).toArray();
            System.out.println("countRangeSums(" + Arrays.toString(numbers) + ", " + lower + ", " + upper + ") = "
                    + Solution.countRangeSums(numbers, lower, upper));
        } catch (IllegalArgumentException e) {
            System.out.println("Could not read \"" + input + "\". " + USAGE);
        }
    }
}
