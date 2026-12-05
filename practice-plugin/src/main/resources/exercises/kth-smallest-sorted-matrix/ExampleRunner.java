package com.jinloes.practice;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE = "Input: rows separated by semicolons and k after a pipe, for example: 1,5,9;10,11,13;12,13,15|8";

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
        String[] halves = input.trim().split("\\|", -1);
        if (halves.length != 2) {
            System.out.println(USAGE);
            return;
        }
        try {
            String[] rows = halves[0].split(";", -1);
            int[][] matrix = new int[rows.length][];
            for (int i = 0; i < rows.length; i++) {
                matrix[i] = Arrays.stream(rows[i].trim().split(",")).mapToInt(p -> Integer.parseInt(p.trim())).toArray();
                if (matrix[i].length != rows.length) {
                    System.out.println(USAGE);
                    return;
                }
            }
            int k = Integer.parseInt(halves[1].trim());
            if (k < 1 || k > rows.length * rows.length) {
                System.out.println(USAGE);
                return;
            }
            System.out.println(new Solution().kthSmallest(matrix, k));
        } catch (NumberFormatException e) {
            System.out.println(USAGE);
        }
    }

    private static void runExamples() {
        assertThat(new Solution().kthSmallest(new int[][]{{1, 5, 9}, {10, 11, 13}, {12, 13, 15}}, 8)).isEqualTo(13);
        assertThat(new Solution().kthSmallest(new int[][]{{-5}}, 1)).isEqualTo(-5);
        assertThat(new Solution().kthSmallest(new int[][]{{1, 2}, {1, 3}}, 2)).isEqualTo(1);
        System.out.println("Examples passed: 3");
    }
}
