package com.jinloes.practice;

public final class Solution {
    public int pivotIndex(int[] numbers) {
        if (numbers == null) {
            throw new IllegalArgumentException("numbers must not be null");
        }
        long total = 0L;
        for (int value : numbers) {
            total += value;
        }
        long left = 0L;
        for (int i = 0; i < numbers.length; i++) {
            long right = total - left - numbers[i];
            if (left == right) {
                return i;
            }
            left += numbers[i];
        }
        return -1;
    }
}
