package com.jinloes.practice;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Solution {
    public static List<Integer> findMissing(int[] numbers) {
        if (numbers == null) {
            throw new IllegalArgumentException("numbers must not be null");
        }
        Set<Integer> seen = new HashSet<>();
        for (int value : numbers) {
            seen.add(value);
        }
        List<Integer> missing = new ArrayList<>();
        // Wrong: the loop stops before n, so a missing n is never reported.
        for (int candidate = 1; candidate < numbers.length; candidate++) {
            if (!seen.contains(candidate)) {
                missing.add(candidate);
            }
        }
        return missing;
    }
}
