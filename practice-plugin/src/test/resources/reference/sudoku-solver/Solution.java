package com.jinloes.practice;

public class Solution {
    public static boolean solveSudoku(char[][] board) {
        if (board == null || board.length != 9) {
            throw new IllegalArgumentException("board must have 9 rows");
        }
        boolean[][] rows = new boolean[9][10];
        boolean[][] cols = new boolean[9][10];
        boolean[][] boxes = new boolean[9][10];
        boolean consistent = true;
        for (int r = 0; r < 9; r++) {
            if (board[r] == null || board[r].length != 9) {
                throw new IllegalArgumentException("each row must have 9 cells");
            }
            for (int c = 0; c < 9; c++) {
                char ch = board[r][c];
                if (ch == '.') {
                    continue;
                }
                if (ch < '1' || ch > '9') {
                    throw new IllegalArgumentException("invalid cell " + ch);
                }
                int d = ch - '0';
                int b = 3 * (r / 3) + c / 3;
                if (rows[r][d] || cols[c][d] || boxes[b][d]) {
                    consistent = false;
                }
                rows[r][d] = true;
                cols[c][d] = true;
                boxes[b][d] = true;
            }
        }
        return consistent && fill(board, 0, rows, cols, boxes);
    }

    private static boolean fill(char[][] board, int index, boolean[][] rows, boolean[][] cols, boolean[][] boxes) {
        while (index < 81 && board[index / 9][index % 9] != '.') {
            index++;
        }
        if (index == 81) {
            return true;
        }
        int r = index / 9;
        int c = index % 9;
        int b = 3 * (r / 3) + c / 3;
        for (int d = 1; d <= 9; d++) {
            if (rows[r][d] || cols[c][d] || boxes[b][d]) {
                continue;
            }
            rows[r][d] = true;
            cols[c][d] = true;
            boxes[b][d] = true;
            board[r][c] = (char) ('0' + d);
            if (fill(board, index + 1, rows, cols, boxes)) {
                return true;
            }
            board[r][c] = '.';
            rows[r][d] = false;
            cols[c][d] = false;
            boxes[b][d] = false;
        }
        return false;
    }
}
