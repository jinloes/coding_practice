package com.jinloes.practice;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE = "Input: first array, second array and k separated by semicolons, for example: 1,7,11;2,4,6;3";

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
        String[] parts = input.trim().split(";", -1);
        if (parts.length != 3) {
            System.out.println(USAGE);
            return;
        }
        try {
            int[] first = parseArray(parts[0]);
            int[] second = parseArray(parts[1]);
            int k = Integer.parseInt(parts[2].trim());
            if (k < 0 || !sorted(first) || !sorted(second)) {
                System.out.println(USAGE);
                return;
            }
            System.out.println(format(new Solution().smallestPairs(first, second, k)));
        } catch (NumberFormatException e) {
            System.out.println(USAGE);
        }
    }

    private static void runExamples() {
        assertThat(new Solution().smallestPairs(new int[]{1, 7, 11}, new int[]{2, 4, 6}, 3))
                .containsExactly(new int[]{1, 2}, new int[]{1, 4}, new int[]{1, 6});
        assertThat(new Solution().smallestPairs(new int[]{1, 1, 2}, new int[]{1, 2, 3}, 2))
                .containsExactly(new int[]{1, 1}, new int[]{1, 1});
        assertThat(new Solution().smallestPairs(new int[]{1, 2}, new int[]{3}, 5))
                .containsExactly(new int[]{1, 3}, new int[]{2, 3});
        System.out.println("Examples passed: 3");
    }

    private static int[] parseArray(String text) {
        String trimmed = text.trim();
        if (trimmed.isEmpty()) {
            return new int[0];
        }
        return Arrays.stream(trimmed.split(",")).mapToInt(part -> Integer.parseInt(part.trim())).toArray();
    }

    private static boolean sorted(int[] values) {
        for (int i = 1; i < values.length; i++) {
            if (values[i - 1] > values[i]) {
                return false;
            }
        }
        return true;
    }

    private static String format(List<int[]> pairs) {
        return pairs.stream().map(Arrays::toString).toList().toString();
    }
}
