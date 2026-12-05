package com.jinloes.practice;

public class Solution {
    public static int minSubArrayLen(int target, int[] numbers) {
        if (numbers == null || target <= 0) {
            throw new IllegalArgumentException("invalid arguments");
        }
        int best = Integer.MAX_VALUE;
        long sum = 0;
        int left = 0;
        for (int right = 0; right < numbers.length; right++) {
            sum += numbers[right];
            while (sum >= target) {
                best = Math.min(best, right - left + 1);
                sum -= numbers[left++];
            }
        }
        return best == Integer.MAX_VALUE ? 0 : best;
    }
}
