package com.jinloes.practice;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE =
            "Input: rows of 0/1 separated by semicolons, for example: 10100;10111;11111;10010";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args));
            return;
        }
        assertThat(Solution.largestSquareArea(parseGrid("10100;10111;11111;10010"))).isEqualTo(4);
        assertThat(Solution.largestSquareArea(parseGrid("01;10"))).isEqualTo(1);
        assertThat(Solution.largestSquareArea(parseGrid("00;00"))).isEqualTo(0);
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        try {
            char[][] grid = parseGrid(input);
            System.out.println(Solution.largestSquareArea(grid));
        } catch (RuntimeException exception) {
            System.out.println(USAGE);
        }
    }

    private static char[][] parseGrid(String input) {
        String trimmed = input.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Empty grid");
        }
        String[] rows = trimmed.split(";");
        char[][] grid = new char[rows.length][];
        for (int i = 0; i < rows.length; i++) {
            String row = rows[i].trim();
            if (row.isEmpty()) {
                throw new IllegalArgumentException("Empty row");
            }
            grid[i] = row.toCharArray();
        }
        return grid;
    }
}
