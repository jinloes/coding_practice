package com.jinloes.practice;

import java.util.ArrayList;
import java.util.List;

public class Solution {
    public static List<List<Integer>> factorCombinations(int n) {
        if (n < 1) {
            throw new IllegalArgumentException("n must be at least 1");
        }
        List<List<Integer>> result = new ArrayList<>();
        search(n, 2, new ArrayList<>(), result);
        return result;
    }

    private static void search(int remaining, int minFactor, List<Integer> current, List<List<Integer>> result) {
        for (long f = minFactor; f * f <= remaining; f++) {
            if (remaining % f == 0) {
                int factor = (int) f;
                int cofactor = remaining / factor;
                current.add(factor);
                current.add(cofactor);
                result.add(new ArrayList<>(current));
                current.remove(current.size() - 1);
                search(cofactor, factor, current, result);
                current.remove(current.size() - 1);
            }
        }
    }
}
