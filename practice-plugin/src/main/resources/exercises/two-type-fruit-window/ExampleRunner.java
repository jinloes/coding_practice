package com.jinloes.practice;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE = "Input: the type IDs, for example: [1, 2, 3, 2, 2]";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        assertThat(Solution.longestTwoTypes(new int[]{1, 2, 1}))
                .as("Example 1: longestTwoTypes([1, 2, 1])").isEqualTo(3);
        assertThat(Solution.longestTwoTypes(new int[]{0, 1, 2, 2}))
                .as("Example 2: longestTwoTypes([0, 1, 2, 2])").isEqualTo(3);
        assertThat(Solution.longestTwoTypes(new int[]{1, 2, 3, 2, 2}))
                .as("Example 3: longestTwoTypes([1, 2, 3, 2, 2])").isEqualTo(4);
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        int[] trees;
        try {
            trees = parseInts(input);
        } catch (NumberFormatException exception) {
            System.out.println("Could not read \"" + input + "\" as integers. " + USAGE);
            return;
        }
        System.out.println("longestTwoTypes(" + Arrays.toString(trees) + ") = " + Solution.longestTwoTypes(trees));
    }

    private static int[] parseInts(String input) {
        String cleaned = input.replace('[', ' ').replace(']', ' ').replace(',', ' ').trim();
        if (cleaned.isEmpty()) {
            return new int[0];
        }
        String[] tokens = cleaned.split("\\s+");
        int[] values = new int[tokens.length];
        for (int i = 0; i < tokens.length; i++) {
            values[i] = Integer.parseInt(tokens[i]);
        }
        return values;
    }
}
