package com.jinloes.practice;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE = "Input: count and target separated by a space, for example: 3 15";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        assertThat(Solution.digitCombinations(3, 7)).as("digitCombinations(3, 7)").containsExactly(List.of(1, 2, 4));
        assertThat(Solution.digitCombinations(3, 9)).as("digitCombinations(3, 9)")
                .containsExactly(List.of(1, 2, 6), List.of(1, 3, 5), List.of(2, 3, 4));
        assertThat(Solution.digitCombinations(4, 1)).as("digitCombinations(4, 1)").isEmpty();
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        String[] parts = input.split("\\s+");
        if (parts.length != 2) {
            System.out.println("Expected two integers. " + USAGE);
            return;
        }
        int count;
        int target;
        try {
            count = Integer.parseInt(parts[0]);
            target = Integer.parseInt(parts[1]);
        } catch (NumberFormatException exception) {
            System.out.println("Could not read \"" + input + "\" as integers. " + USAGE);
            return;
        }
        if (count < 1 || count > 9) {
            System.out.println("The count must be between 1 and 9. " + USAGE);
            return;
        }
        System.out.println("digitCombinations(" + count + ", " + target + ") = "
                + Solution.digitCombinations(count, target));
    }
}
