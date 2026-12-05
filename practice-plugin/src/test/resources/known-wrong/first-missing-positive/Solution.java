package com.jinloes.practice;

import java.util.HashSet;
import java.util.Set;

public class Solution {
    public static int firstMissingPositive(int[] numbers) {
        if (numbers == null) {
            throw new IllegalArgumentException("numbers must not be null");
        }
        Set<Integer> seen = new HashSet<>();
        for (int value : numbers) {
            seen.add(value);
        }
        // Wrong: stops at numbers.length and never reports length + 1.
        for (int candidate = 1; candidate < numbers.length; candidate++) {
            if (!seen.contains(candidate)) {
                return candidate;
            }
        }
        return numbers.length;
    }
}
