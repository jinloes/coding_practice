package com.jinloes.practice;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE = "Input: one integer n, for example: 36";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        assertThat(Solution.factorCombinations(12)).as("factorCombinations(12)")
                .containsExactlyInAnyOrder(List.of(2, 2, 3), List.of(2, 6), List.of(3, 4));
        assertThat(Solution.factorCombinations(8)).as("factorCombinations(8)")
                .containsExactlyInAnyOrder(List.of(2, 2, 2), List.of(2, 4));
        assertThat(Solution.factorCombinations(13)).as("factorCombinations(13)").isEmpty();
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        int n;
        try {
            n = Integer.parseInt(input);
        } catch (NumberFormatException exception) {
            System.out.println("Could not read \"" + input + "\" as an integer. " + USAGE);
            return;
        }
        if (n < 1) {
            System.out.println("n must be at least 1. " + USAGE);
            return;
        }
        System.out.println("factorCombinations(" + n + ") = " + Solution.factorCombinations(n));
    }
}
