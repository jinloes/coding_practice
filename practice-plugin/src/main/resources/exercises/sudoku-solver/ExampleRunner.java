package com.jinloes.practice;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE = "Input: nine 9-character rows separated by spaces, using digits 1-9 and . for blanks, for example: 34....7.5 19.765... 7.5..2... 42..8..53 ...65..2. ..3421987 .19.7.534 .76...2.. 5..2...7.";
    private static final String[] PUZZLE = {"34....7.5", "19.765...", "7.5..2...", "42..8..53", "...65..2.",
            "..3421987", ".19.7.534", ".76...2..", "5..2...7."};

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args).trim());
            return;
        }
        char[][] board = grid(PUZZLE);
        assertThat(Solution.solveSudoku(board)).as("typical puzzle").isTrue();
        assertThat(isSolved(board)).as("typical puzzle solved").isTrue();

        String[] stuck = {"12345678.", "........9", ".........", ".........", ".........", ".........", ".........",
                ".........", "........."};
        char[][] stuckBoard = grid(stuck);
        assertThat(Solution.solveSudoku(stuckBoard)).as("unsolvable").isFalse();
        assertThat(stuckBoard).as("unsolvable board unchanged").isEqualTo(grid(stuck));

        char[][] again = grid(board);
        assertThat(Solution.solveSudoku(again)).as("complete grid").isTrue();
        assertThat(again).as("complete grid unchanged").isEqualTo(board);
        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        String[] args = input.isEmpty() ? new String[0] : input.split("\\s+");
        if (args.length != 9) {
            System.out.println("Expected nine rows. " + USAGE);
            return;
        }
        for (String row : args) {
            if (!row.matches("[1-9.]{9}")) {
                System.out.println("Could not read \"" + row + "\" as a row. " + USAGE);
                return;
            }
        }
        char[][] board = grid(args);
        boolean solved = Solution.solveSudoku(board);
        System.out.println("solveSudoku returned " + solved);
        for (char[] row : board) {
            System.out.println(new String(row));
        }
    }

    private static char[][] grid(String[] rows) {
        char[][] board = new char[rows.length][];
        for (int i = 0; i < rows.length; i++) {
            board[i] = rows[i].toCharArray();
        }
        return board;
    }

    private static char[][] grid(char[][] source) {
        return Arrays.stream(source).map(char[]::clone).toArray(char[][]::new);
    }

    private static boolean isSolved(char[][] board) {
        for (int i = 0; i < 9; i++) {
            boolean[] row = new boolean[10];
            boolean[] col = new boolean[10];
            boolean[] box = new boolean[10];
            for (int j = 0; j < 9; j++) {
                int a = board[i][j] - '0';
                int b = board[j][i] - '0';
                int c = board[3 * (i / 3) + j / 3][3 * (i % 3) + j % 3] - '0';
                if (a < 1 || a > 9 || b < 1 || b > 9 || c < 1 || c > 9 || row[a] || col[b] || box[c]) {
                    return false;
                }
                row[a] = true;
                col[b] = true;
                box[c] = true;
            }
        }
        return true;
    }
}
