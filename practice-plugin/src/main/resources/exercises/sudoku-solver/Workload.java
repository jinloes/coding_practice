package com.jinloes.practice;

/**
 * Scaling workload for Sudoku Solver. Search is exponential in the number of empty cells, so the
 * probe solves one fixed puzzle "size" times, rebuilding the board each time; time grows linearly
 * with size and no results are retained.
 */
final class Workload {
    static final String UNIT = "solve";
    static final int[] SIZES = {16, 32, 64, 128, 256};

    private static final String[] PUZZLE = {"34....7.5", "19.765...", "7.5..2...", "42..8..53", "...65..2.",
            "..3421987", ".19.7.534", ".76...2..", "5..2...7."};

    private Workload() {}

    static Object prepare(int size) {
        return size;
    }

    static void run(Object state) {
        int repeats = (Integer) state;
        for (int i = 0; i < repeats; i++) {
            char[][] board = new char[9][];
            for (int r = 0; r < 9; r++) {
                board[r] = PUZZLE[r].toCharArray();
            }
            if (!Solution.solveSudoku(board)) {
                throw new IllegalStateException("Puzzle should be solvable");
            }
        }
    }

    static int units(int size) {
        return size;
    }
}
