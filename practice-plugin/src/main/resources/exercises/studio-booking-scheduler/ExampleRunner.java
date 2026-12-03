package com.jinloes.practice;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE =
            "Input: resetGap maintenanceEvery maintenanceTime | bookings, for example: 1 2 4 | [[0, 2], [3, 5], [6, 8], [11, 13]]";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        assertThat(Solution.assignStudios(pairs(new int[]{0, 4, 2, 5, 5, 8, 6, 9}), 1, 0, 0))
                .as("Example 1: assignStudios([[0, 4], [2, 5], [5, 8], [6, 9]], 1, 0, 0)")
                .containsExactly(0, 1, 0, 1);
        assertThat(Solution.assignStudios(pairs(new int[]{0, 2, 3, 5, 6, 8, 11, 13}), 1, 2, 4))
                .as("Example 2: assignStudios([[0, 2], [3, 5], [6, 8], [11, 13]], 1, 2, 4)")
                .containsExactly(0, 0, 1, 0);
        assertThat(Solution.assignStudios(pairs(new int[]{5, 8, 0, 5, 0, 3, 4, 7}), 1, 0, 0))
                .as("Example 3: assignStudios([[5, 8], [0, 5], [0, 3], [4, 7]], 1, 0, 0)")
                .containsExactly(2, 1, 0, 0);
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        String[] parts = input.split("\\|", -1);
        if (parts.length != 2) {
            System.out.println("Expected '|' between parameters and bookings. " + USAGE);
            return;
        }
        int[] params;
        int[] flat;
        try {
            params = parseInts(parts[0]);
            flat = parseInts(parts[1]);
        } catch (NumberFormatException exception) {
            System.out.println("Could not read \"" + input + "\" as integers. " + USAGE);
            return;
        }
        if (params.length != 3) {
            System.out.println("Expected three integers before '|': resetGap maintenanceEvery maintenanceTime. " + USAGE);
            return;
        }
        if (flat.length % 2 != 0) {
            System.out.println("Every booking needs a start and an end. " + USAGE);
            return;
        }
        int[][] bookings = pairs(flat);
        int[] assigned = Solution.assignStudios(bookings, params[0], params[1], params[2]);
        System.out.println("assignStudios(" + Arrays.deepToString(bookings)
                + ", " + params[0] + ", " + params[1] + ", " + params[2] + ") = "
                + Arrays.toString(assigned));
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

    private static int[][] pairs(int[] flat) {
        int[][] result = new int[flat.length / 2][];
        for (int i = 0; i < result.length; i++) {
            result[i] = new int[]{flat[2 * i], flat[2 * i + 1]};
        }
        return result;
    }
}
