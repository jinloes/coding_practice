package com.jinloes.practice;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE =
            "Input: needle and haystack separated by a space; use - for an empty string, for example: ace abcde";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        assertThat(Solution.isSubsequence("ace", "abcde"))
                .as("Example 1: isSubsequence(\"ace\", \"abcde\")").isTrue();
        assertThat(Solution.isSubsequence("aec", "abcde"))
                .as("Example 2: isSubsequence(\"aec\", \"abcde\")").isFalse();
        assertThat(Solution.isSubsequence("", "xyz"))
                .as("Example 3: isSubsequence(\"\", \"xyz\")").isTrue();
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        String[] parts = input.split("\\s+");
        if (parts.length != 2) {
            System.out.println("Expected exactly two strings. " + USAGE);
            return;
        }
        String needle = "-".equals(parts[0]) ? "" : parts[0];
        String haystack = "-".equals(parts[1]) ? "" : parts[1];
        System.out.println("isSubsequence(\"" + needle + "\", \"" + haystack + "\") = "
                + Solution.isSubsequence(needle, haystack));
    }
}
