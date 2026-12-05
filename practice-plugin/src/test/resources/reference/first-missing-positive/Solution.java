package com.jinloes.practice;

public class Solution {
    public static int firstMissingPositive(int[] numbers) {
        if (numbers == null) {
            throw new IllegalArgumentException("numbers must not be null");
        }
        int n = numbers.length;
        for (int i = 0; i < n; i++) {
            while (numbers[i] >= 1 && numbers[i] <= n && numbers[numbers[i] - 1] != numbers[i]) {
                int target = numbers[i] - 1;
                int swap = numbers[target];
                numbers[target] = numbers[i];
                numbers[i] = swap;
            }
        }
        for (int i = 0; i < n; i++) {
            if (numbers[i] != i + 1) {
                return i + 1;
            }
        }
        return n + 1;
    }
}
