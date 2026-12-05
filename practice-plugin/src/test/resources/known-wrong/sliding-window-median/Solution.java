package com.jinloes.practice;

import java.util.Arrays;

public class Solution {
    public double[] medianSlidingWindow(int[] numbers, int k) {
        if (numbers == null || k < 1 || k > numbers.length) {
            throw new IllegalArgumentException("invalid window");
        }
        double[] result = new double[numbers.length - k + 1];
        for (int i = 0; i < result.length; i++) {
            int[] window = Arrays.copyOfRange(numbers, i, i + k);
            Arrays.sort(window);
            result[i] = k % 2 == 1 ? window[k / 2] : (window[k / 2 - 1] + window[k / 2]) / 2.0;
        }
        return result;
    }
}
