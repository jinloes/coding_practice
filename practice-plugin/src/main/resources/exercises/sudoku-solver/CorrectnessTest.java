package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CorrectnessTest {
    private static final String[] PUZZLE = {"34....7.5", "19.765...", "7.5..2...", "42..8..53", "...65..2.",
            "..3421987", ".19.7.534", ".76...2..", "5..2...7."};

    @Test
    void emptyBoardIsSolvable() {
        char[][] board = grid(blank());
        assertThat(Solution.solveSudoku(board)).isTrue();
        assertThat(isSolved(board)).isTrue();
    }

    @Test
    void givensAreKept() {
        char[][] board = grid(PUZZLE);
        assertThat(Solution.solveSudoku(board)).isTrue();
        assertThat(isSolved(board)).isTrue();
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (PUZZLE[r].charAt(c) != '.') {
                    assertThat(board[r][c]).isEqualTo(PUZZLE[r].charAt(c));
                }
            }
        }
    }

    @Test
    void boxSharedDigitsAreRespected() {
        String[] rows = blank();
        rows[0] = "123......";
        rows[1] = "456......";
        char[][] board = grid(rows);
        assertThat(Solution.solveSudoku(board)).isTrue();
        assertThat(isSolved(board)).isTrue();
        assertThat(board[2][0]).isIn('7', '8', '9');
    }

    @Test
    void duplicateInRowIsUnsolvableAndUnchanged() {
        String[] rows = blank();
        rows[0] = "55.......";
        assertUnsolvable(rows);
    }

    @Test
    void duplicateInColumnIsUnsolvableAndUnchanged() {
        String[] rows = blank();
        rows[0] = "7........";
        rows[8] = "7........";
        assertUnsolvable(rows);
    }

    @Test
    void duplicateInBoxIsUnsolvableAndUnchanged() {
        String[] rows = blank();
        rows[0] = "3........";
        rows[1] = ".3.......";
        assertUnsolvable(rows);
    }

    @Test
    void failedSearchRestoresTheBoard() {
        String[] rows = blank();
        rows[0] = "12345678.";
        rows[1] = "........9";
        assertUnsolvable(rows);
    }

    @Test
    void wrongShapeThrows() {
        assertThatThrownBy(() -> Solution.solveSudoku(null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Solution.solveSudoku(new char[8][9])).isInstanceOf(IllegalArgumentException.class);
        char[][] ragged = grid(blank());
        ragged[4] = new char[8];
        assertThatThrownBy(() -> Solution.solveSudoku(ragged)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void invalidCharacterThrows() {
        String[] rows = blank();
        rows[3] = "....0....";
        assertThatThrownBy(() -> Solution.solveSudoku(grid(rows))).isInstanceOf(IllegalArgumentException.class);
        rows[3] = "....x....";
        assertThatThrownBy(() -> Solution.solveSudoku(grid(rows))).isInstanceOf(IllegalArgumentException.class);
    }

    private static void assertUnsolvable(String[] rows) {
        char[][] board = grid(rows);
        assertThat(Solution.solveSudoku(board)).isFalse();
        assertThat(board).isEqualTo(grid(rows));
    }

    private static String[] blank() {
        String[] rows = new String[9];
        java.util.Arrays.fill(rows, ".........");
        return rows;
    }

    private static char[][] grid(String[] rows) {
        char[][] board = new char[rows.length][];
        for (int i = 0; i < rows.length; i++) {
            board[i] = rows[i].toCharArray();
        }
        return board;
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
