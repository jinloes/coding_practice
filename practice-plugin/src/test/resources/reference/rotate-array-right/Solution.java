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
        int k = steps % n;
        reverse(numbers, 0, n - 1);
        reverse(numbers, 0, k - 1);
        reverse(numbers, k, n - 1);
    }

    private static void reverse(int[] numbers, int from, int to) {
        while (from < to) {
            int temp = numbers[from];
            numbers[from++] = numbers[to];
            numbers[to--] = temp;
        }
    }
}
