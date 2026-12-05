package com.jinloes.practice;

public class Solution {
    /** Bug: accumulates prefix sums in an int, so large values overflow. */
    public static long countRangeSums(int[] numbers, long lower, long upper) {
        if (numbers == null || numbers.length == 0 || numbers.length > 100_000 || lower > upper) {
            throw new IllegalArgumentException("invalid input");
        }
        int n = numbers.length;
        long count = 0;
        for (int i = 0; i < n; i++) {
            int sum = 0;
            for (int j = i; j < n; j++) {
                sum += numbers[j];
                if (sum >= lower && sum <= upper) {
                    count++;
                }
            }
        }
        return count;
    }
}
