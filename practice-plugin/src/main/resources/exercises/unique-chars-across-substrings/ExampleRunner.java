package com.jinloes.practice;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE = "Input: a string of uppercase letters, for example: ABA";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        assertThat(Solution.uniqueCharSum("ABC")).as("uniqueCharSum(\"ABC\")").isEqualTo(10L);
        assertThat(Solution.uniqueCharSum("ABA")).as("uniqueCharSum(\"ABA\")").isEqualTo(8L);
        assertThat(Solution.uniqueCharSum("LEET")).as("uniqueCharSum(\"LEET\")").isEqualTo(12L);
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        String[] args = input.isEmpty() ? new String[0] : input.split("\\s+");
        try {
            System.out.println("uniqueCharSum(\"" + input + "\") = " + Solution.uniqueCharSum(input));
        } catch (IllegalArgumentException e) {
            System.out.println("Could not read \"" + input + "\". " + USAGE);
        }
    }
}
