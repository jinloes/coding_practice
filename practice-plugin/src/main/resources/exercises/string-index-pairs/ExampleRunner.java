package com.jinloes.practice;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE =
            "Input: text|word1,word2,... for example: sunsetbeachsand|set,beach,sunset,and";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        Solution solution = new Solution();
        assertThat(solution.indexPairs("sunsetbeachsand", new String[]{"set", "beach", "sunset", "and"}))
                .isDeepEqualTo(new int[][]{{0, 5}, {3, 5}, {6, 10}, {12, 14}});
        assertThat(solution.indexPairs("ababa", new String[]{"aba", "ab"}))
                .isDeepEqualTo(new int[][]{{0, 1}, {0, 2}, {2, 3}, {2, 4}});
        assertThat(solution.indexPairs("abc", new String[]{"x"})).isEmpty();
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        if (!input.matches("[a-z]*\\|[a-z]+(\\s*,\\s*[a-z]+)*")) {
            System.out.println(USAGE);
            return;
        }
        String[] parts = input.split("\\|", -1);
        String[] words = parts[1].trim().split("\\s*,\\s*");
        System.out.println(Arrays.deepToString(new Solution().indexPairs(parts[0], words)));
    }
}
