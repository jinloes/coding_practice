package com.jinloes.practice;

import java.util.Arrays;

public class Solution {
    /** Bug: greedy first-fit into the k groups without backtracking. */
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
        int[] sorted = numbers.clone();
        Arrays.sort(sorted);
        int[] groups = new int[k];
        for (int i = sorted.length - 1; i >= 0; i--) {
            boolean placed = false;
            for (int g = 0; g < k && !placed; g++) {
                if (groups[g] + sorted[i] <= target) {
                    groups[g] += sorted[i];
                    placed = true;
                }
            }
            if (!placed) {
                return false;
            }
        }
        return true;
    }
}
