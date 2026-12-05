package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    private static final String[] PUZZLE = {"34....7.5", "19.765...", "7.5..2...", "42..8..53", "...65..2.",
            "..3421987", ".19.7.534", ".76...2..", "5..2...7."};

    @Test
    void typicalPuzzleIsSolved() {
        char[][] board = grid(PUZZLE);
        assertThat(Solution.solveSudoku(board)).isTrue();
        assertThat(isSolved(board)).as("solved board").isTrue();
        char[][] givens = grid(PUZZLE);
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (givens[r][c] != '.') {
                    assertThat(board[r][c]).as("given at " + r + "," + c).isEqualTo(givens[r][c]);
                }
            }
        }
    }

    @Test
    void cellWithNoCandidateIsUnsolvable() {
        String[] rows = {"12345678.", "........9", ".........", ".........", ".........", ".........", ".........",
                ".........", "........."};
        char[][] board = grid(rows);
        assertThat(Solution.solveSudoku(board)).isFalse();
        assertThat(board).isEqualTo(grid(rows));
    }

    @Test
    void completeGridIsLeftUnchanged() {
        char[][] board = grid(PUZZLE);
        assertThat(Solution.solveSudoku(board)).isTrue();
        char[][] solved = grid(board);
        assertThat(Solution.solveSudoku(board)).isTrue();
        assertThat(board).isEqualTo(solved);
    }

    private static char[][] grid(String[] rows) {
        char[][] board = new char[rows.length][];
        for (int i = 0; i < rows.length; i++) {
            board[i] = rows[i].toCharArray();
        }
        return board;
    }

    private static char[][] grid(char[][] source) {
        char[][] copy = new char[source.length][];
        for (int i = 0; i < source.length; i++) {
            copy[i] = source[i].clone();
        }
        return copy;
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
