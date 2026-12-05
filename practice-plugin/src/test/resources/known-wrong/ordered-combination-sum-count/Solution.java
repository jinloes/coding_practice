package com.jinloes.practice;

import java.util.HashSet;
import java.util.Set;

public class Solution {
    /** Bug: loops are swapped, so it counts unordered combinations instead of ordered sequences. */
    public static long countOrdered(int[] numbers, int target) {
        if (numbers == null || numbers.length == 0 || numbers.length > 50 || target < 0 || target > 100000) {
            throw new IllegalArgumentException("invalid input");
        }
        Set<Integer> seen = new HashSet<>();
        for (int value : numbers) {
            if (value < 1 || !seen.add(value)) {
                throw new IllegalArgumentException("numbers must be distinct and positive");
            }
        }
        long[] ways = new long[target + 1];
        ways[0] = 1;
        for (int value : numbers) {
            for (int t = value; t <= target; t++) {
                ways[t] += ways[t - value];
            }
        }
        return ways[target];
    }
}
