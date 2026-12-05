package com.jinloes.practice;

public class Solution {
    /** Bug: ignores the 3-by-3 box rule. */
    public static boolean solveSudoku(char[][] board) {
        if (board == null || board.length != 9) {
            throw new IllegalArgumentException("board must have 9 rows");
        }
        for (char[] row : board) {
            if (row == null || row.length != 9) {
                throw new IllegalArgumentException("each row must have 9 cells");
            }
            for (char ch : row) {
                if (ch != '.' && (ch < '1' || ch > '9')) {
                    throw new IllegalArgumentException("invalid cell " + ch);
                }
            }
        }
        for (int i = 0; i < 9; i++) {
            boolean[] rowSeen = new boolean[10];
            boolean[] colSeen = new boolean[10];
            for (int j = 0; j < 9; j++) {
                if (board[i][j] != '.' && seen(rowSeen, board[i][j])) {
                    return false;
                }
                if (board[j][i] != '.' && seen(colSeen, board[j][i])) {
                    return false;
                }
            }
        }
        return fill(board, 0);
    }

    private static boolean seen(boolean[] marks, char ch) {
        boolean was = marks[ch - '0'];
        marks[ch - '0'] = true;
        return was;
    }

    private static boolean fill(char[][] board, int index) {
        while (index < 81 && board[index / 9][index % 9] != '.') {
            index++;
        }
        if (index == 81) {
            return true;
        }
        int r = index / 9;
        int c = index % 9;
        for (char d = '1'; d <= '9'; d++) {
            boolean clash = false;
            for (int i = 0; i < 9; i++) {
                if (board[r][i] == d || board[i][c] == d) {
                    clash = true;
                }
            }
            if (clash) {
                continue;
            }
            board[r][c] = d;
            if (fill(board, index + 1)) {
                return true;
            }
            board[r][c] = '.';
        }
        return false;
    }
}
