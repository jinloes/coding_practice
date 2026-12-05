package com.jinloes.practice;

public class Solution {
    public static int[] sortedSquares(int[] numbers) {
        if (numbers == null) {
            throw new IllegalArgumentException("numbers must not be null");
        }
        int[] result = new int[numbers.length];
        // Wrong: squares in place order without re-sorting, so negatives come out descending.
        for (int i = 0; i < numbers.length; i++) {
            result[i] = numbers[i] * numbers[i];
        }
        return result;
    }
}
