package com.jinloes.practice;

public class Solution {
    public static void rotate(int[] numbers, int steps) {
        if (numbers == null || steps < 0) {
            throw new IllegalArgumentException("numbers must not be null and steps must not be negative");
        }
        int n = numbers.length;
        if (n == 0) {
            return;
        }
        // Wrong: rotates to the left instead of the right.
        int k = steps % n;
        int[] rotated = new int[n];
        for (int i = 0; i < n; i++) {
            rotated[i] = numbers[(i + k) % n];
        }
        System.arraycopy(rotated, 0, numbers, 0, n);
    }
}
