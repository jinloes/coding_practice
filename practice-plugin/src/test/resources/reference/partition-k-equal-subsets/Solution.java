package com.jinloes.practice;

import java.util.Arrays;

public class Solution {
    public static boolean canPartition(int[] numbers, int k) {
        if (numbers == null || numbers.length == 0 || numbers.length > 16 || k < 1) {
            throw new IllegalArgumentException("invalid input");
        }
        int total = 0;
        for (int value : numbers) {
            if (value < 1 || value > 10000) {
                throw new IllegalArgumentException("numbers must be between 1 and 10000");
            }
            total += value;
        }
        if (k > numbers.length || total % k != 0) {
            return false;
        }
        int target = total / k;
        int n = numbers.length;
        int[] fill = new int[1 << n];
        Arrays.fill(fill, -1);
        fill[0] = 0;
        for (int mask = 0; mask < (1 << n); mask++) {
            if (fill[mask] < 0) {
                continue;
            }
            for (int i = 0; i < n; i++) {
                if ((mask >> i & 1) == 0 && fill[mask] + numbers[i] <= target) {
                    int next = mask | 1 << i;
                    fill[next] = (fill[mask] + numbers[i]) % target;
                }
            }
        }
        return fill[(1 << n) - 1] == 0;
    }
}
