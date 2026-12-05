package com.jinloes.practice;

public class Solution {
    private final long[] prefix;

    public Solution(int[] numbers) {
        if (numbers == null) {
            throw new IllegalArgumentException("numbers must not be null");
        }
        prefix = new long[numbers.length + 1];
        for (int i = 0; i < numbers.length; i++) {
            prefix[i + 1] = prefix[i] + numbers[i];
        }
    }

    public long sumRange(int left, int right) {
        if (left < 0 || right >= prefix.length - 1 || left > right) {
            throw new IllegalArgumentException("invalid range");
        }
        return prefix[right + 1] - prefix[left];
    }
}
