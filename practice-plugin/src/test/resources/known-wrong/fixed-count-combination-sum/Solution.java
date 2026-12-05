package com.jinloes.practice;

import java.util.ArrayList;
import java.util.List;

public class Solution {
    /** Bug: allows a digit to be reused within one combination. */
    public static List<List<Integer>> digitCombinations(int count, int target) {
        if (count < 1 || count > 9) {
            throw new IllegalArgumentException("count must be between 1 and 9");
        }
        List<List<Integer>> result = new ArrayList<>();
        search(1, count, target, new ArrayList<>(), result);
        return result;
    }

    private static void search(int start, int remaining, int target, List<Integer> current,
                               List<List<Integer>> result) {
        if (remaining == 0) {
            if (target == 0) {
                result.add(new ArrayList<>(current));
            }
            return;
        }
        for (int digit = start; digit <= 9 && digit <= target; digit++) {
            current.add(digit);
            search(digit, remaining - 1, target - digit, current, result);
            current.remove(current.size() - 1);
        }
    }
}
