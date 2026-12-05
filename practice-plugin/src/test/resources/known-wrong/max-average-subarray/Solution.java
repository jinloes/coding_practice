package com.jinloes.practice;

public class Solution {
    public static double maxAverage(int[] numbers, int k) {
        if (numbers == null || k < 1 || k > numbers.length) {
            throw new IllegalArgumentException("invalid arguments");
        }
        long window = 0;
        for (int i = 0; i < k; i++) {
            window += numbers[i];
        }
        long best = 0;
        best = Math.max(best, window);
        for (int i = k; i < numbers.length; i++) {
            window += numbers[i] - numbers[i - k];
            best = Math.max(best, window);
        }
        return (double) best / k;
    }
}
