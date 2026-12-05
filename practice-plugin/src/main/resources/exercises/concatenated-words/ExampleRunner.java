package com.jinloes.practice;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE = "Input: comma-separated words, for example: cat,dog,catdog,dogcat,catdogcat,bird";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        runExamples();
    }

    private static void runInput(String input) {
        if (!input.matches("[a-z]+(,[a-z]+)*")) {
            System.out.println(USAGE);
            return;
        }
        String[] words = input.split(",");
        if (new java.util.HashSet<>(List.of(words)).size() != words.length) {
            System.out.println(USAGE);
            return;
        }
        System.out.println(new Solution().findConcatenated(words));
    }

    private static void runExamples() {
        assertThat(new Solution().findConcatenated(
                new String[]{"cat", "dog", "catdog", "dogcat", "catdogcat", "bird"}))
                .containsExactly("catdog", "catdogcat", "dogcat");
        assertThat(new Solution().findConcatenated(new String[]{"a", "b", "c"})).isEmpty();
        assertThat(new Solution().findConcatenated(new String[]{"x", "xx", "xxx", "xxxx"}))
                .containsExactly("xx", "xxx", "xxxx");
        System.out.println("Examples passed: 3");
    }
}
