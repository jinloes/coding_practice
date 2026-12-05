package com.jinloes.practice;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE = "Input: the text and k separated by a space, for example: aabbcc 3";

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
        String[] parts = input.trim().split("\\s+");
        if (parts.length != 2 || !parts[0].matches("[a-z]*")) {
            System.out.println(USAGE);
            return;
        }
        int k;
        try {
            k = Integer.parseInt(parts[1]);
        } catch (NumberFormatException e) {
            System.out.println(USAGE);
            return;
        }
        if (k < 0) {
            System.out.println(USAGE);
            return;
        }
        System.out.println("\"" + new Solution().rearrange(parts[0], k) + "\"");
    }

    private static void runExamples() {
        String first = new Solution().rearrange("aabbcc", 3);
        assertThat(sorted(first)).isEqualTo("aabbcc");
        for (int i = 0; i < first.length(); i++) {
            for (int j = i + 1; j < Math.min(first.length(), i + 3); j++) {
                assertThat(first.charAt(j)).isNotEqualTo(first.charAt(i));
            }
        }
        assertThat(new Solution().rearrange("aaabc", 3)).isEmpty();
        assertThat(sorted(new Solution().rearrange("abc", 0))).isEqualTo("abc");
        System.out.println("Examples passed: 3");
    }

    private static String sorted(String value) {
        char[] chars = value.toCharArray();
        Arrays.sort(chars);
        return new String(chars);
    }
}
