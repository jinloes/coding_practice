package com.jinloes.practice;

import java.util.HashSet;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE = "Input: comma-separated words of equal length, for example: tap,ape,pea,eat,tea";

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
        boolean sameLength = true;
        for (String word : words) {
            sameLength &= word.length() == words[0].length();
        }
        if (!sameLength || new HashSet<>(List.of(words)).size() != words.length) {
            System.out.println(USAGE);
            return;
        }
        System.out.println(new Solution().wordSquares(words));
    }

    private static void runExamples() {
        assertThat(new Solution().wordSquares(new String[]{"ab", "ba"}))
                .containsExactlyInAnyOrder(List.of("ab", "ba"), List.of("ba", "ab"));
        assertThat(new Solution().wordSquares(new String[]{"tap", "ape", "pea", "eat", "tea"}))
                .containsExactlyInAnyOrder(
                        List.of("tap", "ape", "pea"),
                        List.of("ape", "pea", "eat"),
                        List.of("eat", "ape", "tea"));
        assertThat(new Solution().wordSquares(new String[]{"aa"}))
                .containsExactly(List.of("aa", "aa"));
        System.out.println("Examples passed: 3");
    }
}
