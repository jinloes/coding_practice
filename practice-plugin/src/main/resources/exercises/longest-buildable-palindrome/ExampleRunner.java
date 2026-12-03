package com.jinloes.practice;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE = "Input: letters only, for example: abccccdd";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        assertThat(Solution.longestPalindrome("abccccdd")).as("Example 1").isEqualTo(7);
        assertThat(Solution.longestPalindrome("a")).as("Example 2").isEqualTo(1);
        assertThat(Solution.longestPalindrome("Aa")).as("Example 3").isEqualTo(1);
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        if (!input.matches("[A-Za-z]+")) {
            System.out.println(USAGE);
            return;
        }
        System.out.println("longestPalindrome('" + input + "') = " + Solution.longestPalindrome(input));
    }
}
