package com.jinloes.practice;

import java.util.Arrays;

public class Solution {
    public static long closestTripletSum(int[] numbers, int target) {
        if (numbers == null || numbers.length < 3) {
            throw new IllegalArgumentException("Need at least three numbers");
        }
        Arrays.sort(numbers);
        long best = (long) numbers[0] + numbers[1] + numbers[2];
        for (int i = 0; i < numbers.length - 2; i++) {
            int left = i + 1;
            int right = numbers.length - 1;
            while (left < right) {
                long sum = (long) numbers[i] + numbers[left] + numbers[right];
                if (Math.abs(sum - target) <= Math.abs(best - target)) {
                    best = sum;
                }
                if (sum < target) {
                    left++;
                } else if (sum > target) {
                    right--;
                } else {
                    return sum;
                }
            }
        }
        return best;
    }
}
