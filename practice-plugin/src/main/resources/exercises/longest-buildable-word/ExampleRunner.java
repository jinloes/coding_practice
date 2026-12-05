package com.jinloes.practice;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE =
            "Input: words separated by commas, for example: a,banana,app,appl,ap,apply,apple";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        Solution solution = new Solution();
        assertThat(solution.longestWord(new String[]{"w", "wo", "wor", "worl", "world"})).isEqualTo("world");
        assertThat(solution.longestWord(new String[]{"a", "banana", "app", "appl", "ap", "apply", "apple"}))
                .isEqualTo("apple");
        assertThat(solution.longestWord(new String[]{"cat", "dog"})).isEmpty();
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        if (input.isEmpty() || !input.matches("[a-z]+(\\s*,\\s*[a-z]+)*")) {
            System.out.println(USAGE);
            return;
        }
        String[] words = Arrays.stream(input.split("\\s*,\\s*")).toArray(String[]::new);
        System.out.println("\"" + new Solution().longestWord(words) + "\"");
    }
}
