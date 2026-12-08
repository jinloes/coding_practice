package com.jinloes.practice;

public final class Solution {
    private final int[] values;
    private final long[] tree;

    public Solution(int[] numbers) {
        if (numbers == null) {
            throw new IllegalArgumentException("numbers must not be null");
        }
        int n = numbers.length;
        this.values = numbers.clone();
        this.tree = new long[n + 1];
        for (int i = 1; i <= n; i++) {
            tree[i] += values[i - 1];
            int parent = i + (i & -i);
            if (parent <= n) {
                tree[parent] += tree[i];
            }
        }
    }

    public void update(int index, int value) {
        if (index < 0 || index >= values.length) {
            throw new IllegalArgumentException("Index out of range: " + index);
        }
        long delta = (long) value - values[index];
        values[index] = value;
        for (int i = index + 1; i < tree.length; i += i & -i) {
            tree[i] += delta;
        }
    }

    public long sumRange(int left, int right) {
        if (left < 0 || right < left || right >= values.length) {
            throw new IllegalArgumentException("Invalid range: [" + left + ", " + right + "]");
        }
        return prefix(right + 1) - prefix(left);
    }

    private long prefix(int count) {
        long sum = 0L;
        for (int i = count; i > 0; i -= i & -i) {
            sum += tree[i];
        }
        return sum;
    }
}
