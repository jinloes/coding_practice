package com.jinloes.practice;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE =
            "Input: a lowercase word of up to 12 letters (use - for the empty word), for example: word";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        assertThat(Solution.abbreviations("ab")).as("abbreviations(\"ab\")")
                .containsExactly("1b", "2", "a1", "ab");
        assertThat(Solution.abbreviations("abc")).as("abbreviations(\"abc\")")
                .containsExactly("1b1", "1bc", "2c", "3", "a1c", "a2", "ab1", "abc");
        assertThat(Solution.abbreviations("")).as("abbreviations(\"\")").containsExactly("");
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        String word = input.equals("-") ? "" : input;
        if (word.length() > 12 || !word.matches("[a-z]*")) {
            System.out.println("Could not read \"" + input + "\" as a lowercase word. " + USAGE);
            return;
        }
        System.out.println("abbreviations(\"" + word + "\") = " + Solution.abbreviations(word));
    }
}
