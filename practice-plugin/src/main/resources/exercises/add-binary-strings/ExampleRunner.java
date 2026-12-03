package com.jinloes.practice;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE = "Input: <binaryA> <binaryB>, for example: 1010 1011";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        assertThat(Solution.addBinary("11", "1")).as("Example 1").isEqualTo("100");
        assertThat(Solution.addBinary("1010", "1011")).as("Example 2").isEqualTo("10101");
        assertThat(Solution.addBinary("0", "0")).as("Example 3").isEqualTo("0");
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        String[] parts = input.split("\\s+");
        if (parts.length != 2 || !parts[0].matches("[01]+") || !parts[1].matches("[01]+")) {
            System.out.println(USAGE);
            return;
        }
        System.out.println("addBinary('" + parts[0] + "', '" + parts[1] + "') = "
                + Solution.addBinary(parts[0], parts[1]));
    }
}
