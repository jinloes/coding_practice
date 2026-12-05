package com.jinloes.practice;

public class Solution {
    public int kthSmallest(int[][] matrix, int k) {
        int n = matrix.length;
        if (k < 1 || (long) k > (long) n * n) {
            throw new IllegalArgumentException("k out of range");
        }
        long low = matrix[0][0];
        long high = matrix[n - 1][n - 1];
        while (low < high) {
            long mid = low + (high - low) / 2;
            if (countAtMost(matrix, mid) >= k) {
                high = mid;
            } else {
                low = mid + 1;
            }
        }
        return (int) low;
    }

    private static long countAtMost(int[][] matrix, long limit) {
        int n = matrix.length;
        long count = 0;
        int row = n - 1;
        int col = 0;
        while (row >= 0 && col < n) {
            if (matrix[row][col] <= limit) {
                count += row + 1;
                col++;
            } else {
                row--;
            }
        }
        return count;
    }
}
