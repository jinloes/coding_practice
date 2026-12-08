package com.jinloes.practice;

import java.util.Arrays;

public final class Solution {
    public int[] nextGreater(int[] values) {
        if (values == null) {
            throw new IllegalArgumentException("values must not be null");
        }
        int[] result = new int[values.length];
        Arrays.fill(result, -1);
        // Known wrong: uses >= instead of strict > and only compares immediate neighbors.
        for (int i = 0; i + 1 < values.length; i++) {
            if (values[i + 1] >= values[i]) {
                result[i] = values[i + 1];
            }
        }
        return result;
    }
}
