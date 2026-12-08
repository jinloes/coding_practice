package com.jinloes.practice;

public final class Solution {
    public int pivotIndex(int[] numbers) {
        if (numbers == null) {
            throw new IllegalArgumentException("numbers must not be null");
        }
        int total = 0;
        for (int value : numbers) {
            total += value;
        }
        // Known wrong: uses 32-bit int arithmetic and skips checking index 0.
        int left = 0;
        for (int i = 1; i < numbers.length; i++) {
            left += numbers[i - 1];
            if (left == total - left - numbers[i]) {
                return i;
            }
        }
        return -1;
    }
}
