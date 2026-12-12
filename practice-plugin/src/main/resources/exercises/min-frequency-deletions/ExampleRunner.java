package com.jinloes.practice;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE = "Input: a lowercase ASCII string, for example: aaabbbcc";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args));
            return;
        }
        assertThat(Solution.minDeletions("aab")).isEqualTo(0);
        assertThat(Solution.minDeletions("aaabbbcc")).isEqualTo(2);
        assertThat(Solution.minDeletions("ceabaacb")).isEqualTo(2);
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        try {
            System.out.println(Solution.minDeletions(input.trim()));
        } catch (RuntimeException exception) {
            System.out.println(USAGE);
        }
    }
}
