package com.jinloes.practice;

public final class Solution {
    public long maxValue(int[] weights, int[] values, int capacity) {
        if (weights == null || values == null || weights.length != values.length || capacity < 0) {
            throw new IllegalArgumentException("Invalid knapsack arguments");
        }
        long[] dp = new long[capacity + 1];
        for (int i = 0; i < weights.length; i++) {
            int weight = weights[i];
            int value = values[i];
            if (weight < 0 || value < 0) {
                throw new IllegalArgumentException("Weights and values must be non-negative");
            }
            if (weight == 0) {
                for (int w = 0; w <= capacity; w++) {
                    dp[w] += value;
                }
            } else {
                for (int w = capacity; w >= weight; w--) {
                    long candidate = dp[w - weight] + value;
                    if (candidate > dp[w]) {
                        dp[w] = candidate;
                    }
                }
            }
        }
        return dp[capacity];
    }
}
