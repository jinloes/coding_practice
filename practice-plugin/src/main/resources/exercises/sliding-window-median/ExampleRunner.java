package com.jinloes.practice;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE = "Input: numbers and k separated by a pipe, for example: 1,3,-1,-3,5,3,6,7|3";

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
        String[] parts = input.trim().split("\\|", -1);
        if (parts.length != 2) {
            System.out.println(USAGE);
            return;
        }
        try {
            String list = parts[0].trim();
            int[] numbers = list.isEmpty() ? new int[0]
                    : Arrays.stream(list.split(",")).mapToInt(part -> Integer.parseInt(part.trim())).toArray();
            int k = Integer.parseInt(parts[1].trim());
            if (k < 1 || k > numbers.length) {
                System.out.println(USAGE);
                return;
            }
            System.out.println(Arrays.toString(new Solution().medianSlidingWindow(numbers, k)));
        } catch (NumberFormatException e) {
            System.out.println(USAGE);
        }
    }

    private static void runExamples() {
        assertThat(new Solution().medianSlidingWindow(new int[]{1, 3, -1, -3, 5, 3, 6, 7}, 3))
                .containsExactly(1.0, -1.0, -1.0, 3.0, 5.0, 6.0);
        assertThat(new Solution().medianSlidingWindow(new int[]{1, 2}, 2)).containsExactly(1.5);
        assertThat(new Solution().medianSlidingWindow(new int[]{4, 4, 4}, 1)).containsExactly(4.0, 4.0, 4.0);
        System.out.println("Examples passed: 3");
    }
}
