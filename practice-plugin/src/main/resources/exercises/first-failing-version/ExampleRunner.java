package com.jinloes.practice;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE =
            "Input: <totalVersions> <firstFailingOr0>, for example: 5 4";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        assertThat(Solution.firstFailing(5, v -> v >= 4)).as("Example 1").isEqualTo(4);
        assertThat(Solution.firstFailing(1, v -> v >= 1)).as("Example 2").isEqualTo(1);
        assertThat(Solution.firstFailing(5, v -> false)).as("Example 3").isEqualTo(-1);
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        String[] parts = input.split("\\s+");
        if (parts.length != 2) {
            System.out.println(USAGE);
            return;
        }
        try {
            int total = Integer.parseInt(parts[0]);
            int first = Integer.parseInt(parts[1]);
            int result = Solution.firstFailing(total, v -> first > 0 && v >= first);
            System.out.println("firstFailing(" + total + ", first=" + first + ") = " + result);
        } catch (NumberFormatException exception) {
            System.out.println(USAGE);
        }
    }
}
