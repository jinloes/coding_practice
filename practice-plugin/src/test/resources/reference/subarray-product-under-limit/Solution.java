package com.jinloes.practice;

public class Solution {
    public static long countUnder(int[] numbers, int limit) {
        if (limit <= 1) {
            return 0;
        }
        long product = 1;
        long count = 0;
        int left = 0;
        for (int right = 0; right < numbers.length; right++) {
            product *= numbers[right];
            while (product >= limit) {
                product /= numbers[left++];
            }
            count += right - left + 1;
        }
        return count;
    }
}
