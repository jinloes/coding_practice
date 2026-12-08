package com.jinloes.practice;

public final class Solution {
    private final int[] values;

    public Solution(int[] numbers) {
        if (numbers == null) {
            throw new IllegalArgumentException("numbers must not be null");
        }
        // Known wrong: keeps reference directly (mutates/aliases) and uses 32-bit int sum + ignores update.
        this.values = numbers;
    }

    public void update(int index, int value) {
        if (index < 0 || index >= values.length) {
            throw new IllegalArgumentException("Index out of range");
        }
        // Intentionally forgets to update values[index].
    }

    public long sumRange(int left, int right) {
        int sum = 0;
        for (int i = left; i <= right; i++) {
            sum += values[i];
        }
        return sum;
    }
}
