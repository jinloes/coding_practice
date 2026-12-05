package com.jinloes.practice;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE =
            "Input: two strings separated by a space (use - for an empty string), for example: ab#c ad#c";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        assertThat(Solution.equalAfterBackspaces("ab#c", "ad#c"))
                .as("Example 1: equalAfterBackspaces(\"ab#c\", \"ad#c\")").isTrue();
        assertThat(Solution.equalAfterBackspaces("a##c", "#a#c"))
                .as("Example 2: equalAfterBackspaces(\"a##c\", \"#a#c\")").isTrue();
        assertThat(Solution.equalAfterBackspaces("a#c", "b"))
                .as("Example 3: equalAfterBackspaces(\"a#c\", \"b\")").isFalse();
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        String[] parts = input.split("\\s+");
        if (parts.length != 2) {
            System.out.println("Expected exactly two strings. " + USAGE);
            return;
        }
        String first = "-".equals(parts[0]) ? "" : parts[0];
        String second = "-".equals(parts[1]) ? "" : parts[1];
        System.out.println("equalAfterBackspaces(\"" + first + "\", \"" + second + "\") = "
                + Solution.equalAfterBackspaces(first, second));
    }
}
