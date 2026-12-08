package com.jinloes.practice;

import java.util.Arrays;

public final class Solution {
    public int[] nextGreater(int[] values) {
        if (values == null) {
            throw new IllegalArgumentException("values must not be null");
        }
        int n = values.length;
        int[] result = new int[n];
        Arrays.fill(result, -1);
        int[] stack = new int[n];
        int top = 0;
        for (int i = 0; i < n; i++) {
            int current = values[i];
            while (top > 0 && current > values[stack[top - 1]]) {
                result[stack[--top]] = current;
            }
            stack[top++] = i;
        }
        return result;
    }
}
