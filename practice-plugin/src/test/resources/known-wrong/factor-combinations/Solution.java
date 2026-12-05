package com.jinloes.practice;

import java.util.ArrayList;
import java.util.List;

public class Solution {
    /** Bug: only returns two-factor splits and never splits the cofactor further. */
    public static List<List<Integer>> factorCombinations(int n) {
        if (n < 1) {
            throw new IllegalArgumentException("n must be at least 1");
        }
        List<List<Integer>> result = new ArrayList<>();
        for (long f = 2; f * f <= n; f++) {
            if (n % f == 0) {
                result.add(List.of((int) f, (int) (n / f)));
            }
        }
        return result;
    }
}
