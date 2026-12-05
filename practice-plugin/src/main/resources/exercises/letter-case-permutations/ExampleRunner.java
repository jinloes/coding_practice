package com.jinloes.practice;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE =
            "Input: letters and digits of up to 12 characters (use - for the empty text), for example: a1b2";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        assertThat(Solution.casePermutations("a1")).as("casePermutations(\"a1\")")
                .containsExactly("A1", "a1");
        assertThat(Solution.casePermutations("3z4")).as("casePermutations(\"3z4\")")
                .containsExactly("3Z4", "3z4");
        assertThat(Solution.casePermutations("ab")).as("casePermutations(\"ab\")")
                .containsExactly("AB", "Ab", "aB", "ab");
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        String text = input.equals("-") ? "" : input;
        if (text.length() > 12 || !text.matches("[A-Za-z0-9]*")) {
            System.out.println("Could not read \"" + input + "\" as letters and digits. " + USAGE);
            return;
        }
        System.out.println("casePermutations(\"" + text + "\") = " + Solution.casePermutations(text));
    }
}
