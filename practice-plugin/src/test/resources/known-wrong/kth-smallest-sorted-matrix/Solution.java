package com.jinloes.practice;

public class Solution {
    public int kthSmallest(int[][] matrix, int k) {
        int n = matrix.length;
        if (k < 1 || k > n * n) {
            throw new IllegalArgumentException("k out of range");
        }
        return matrix[(k - 1) / n][(k - 1) % n];
    }
}
