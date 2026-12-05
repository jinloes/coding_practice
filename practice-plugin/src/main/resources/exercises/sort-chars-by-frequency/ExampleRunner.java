package com.jinloes.practice;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE =
            "Input: the text (use - for an empty string), for example: tree";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        assertThat(Solution.sortByFrequency("tree"))
                .as("Example 1: sortByFrequency(\"tree\")").isEqualTo("eert");
        assertThat(Solution.sortByFrequency("cccaaa"))
                .as("Example 2: sortByFrequency(\"cccaaa\")").isEqualTo("aaaccc");
        assertThat(Solution.sortByFrequency("Aabb"))
                .as("Example 3: sortByFrequency(\"Aabb\")").isEqualTo("bbAa");
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        if (input.isEmpty() || !input.matches("([A-Za-z0-9]+|-)")) {
            System.out.println("Expected a single alphanumeric token (or - for empty). " + USAGE);
            return;
        }
        String text = "-".equals(input) ? "" : input;
        System.out.println("sortByFrequency(\"" + text + "\") = \"" + Solution.sortByFrequency(text) + "\"");
    }
}
