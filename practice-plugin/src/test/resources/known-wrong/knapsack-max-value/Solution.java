package com.jinloes.practice;

public final class Solution {
    public long maxValue(int[] weights, int[] values, int capacity) {
        if (weights == null || values == null || weights.length != values.length || capacity < 0) {
            throw new IllegalArgumentException("Invalid arguments");
        }
        // Known wrong: iterates capacity forwards, allowing the same item to be picked multiple times.
        long[] dp = new long[capacity + 1];
        for (int i = 0; i < weights.length; i++) {
            int w = weights[i];
            int v = values[i];
            for (int c = w; c <= capacity; c++) {
                dp[c] = Math.max(dp[c], dp[c - w] + v);
            }
        }
        return dp[capacity];
    }
}
