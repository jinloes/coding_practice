package com.jinloes.practice;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE =
            "Input: the array values, for example: [4, 3, 2, 7, 8, 2, 3, 1]";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        assertThat(Solution.findDuplicates(new int[]{4, 3, 2, 7, 8, 2, 3, 1}))
                .as("Example 1: findDuplicates([4, 3, 2, 7, 8, 2, 3, 1])").isEqualTo(List.of(2, 3));
        assertThat(Solution.findDuplicates(new int[]{1, 1, 2}))
                .as("Example 2: findDuplicates([1, 1, 2])").isEqualTo(List.of(1));
        assertThat(Solution.findDuplicates(new int[]{1}))
                .as("Example 3: findDuplicates([1])").isEmpty();
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        int[] numbers;
        try {
            numbers = parseInts(input);
        } catch (IllegalArgumentException exception) {
            System.out.println("Could not read \"" + input + "\". " + USAGE);
            return;
        }
        System.out.println("findDuplicates(" + Arrays.toString(numbers) + ") = "
                + Solution.findDuplicates(numbers.clone()));
    }

    private static int[] parseInts(String text) {
        String cleaned = text.replace('[', ' ').replace(']', ' ').replace(',', ' ').trim();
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
