package com.jinloes.practice;

import java.util.Comparator;
import java.util.TreeSet;

public class Solution {
    public double[] medianSlidingWindow(int[] numbers, int k) {
        if (numbers == null || k < 1 || k > numbers.length) {
            throw new IllegalArgumentException("invalid window");
        }
        Comparator<Integer> order = Comparator.<Integer>comparingInt(i -> numbers[i]).thenComparingInt(i -> i);
        TreeSet<Integer> low = new TreeSet<>(order);
        TreeSet<Integer> high = new TreeSet<>(order);
        double[] result = new double[numbers.length - k + 1];
        for (int i = 0; i < numbers.length; i++) {
            low.add(i);
            high.add(low.pollLast());
            if (high.size() > low.size()) {
                low.add(high.pollFirst());
            }
            if (i >= k) {
                int out = i - k;
                if (!low.remove(out)) {
                    high.remove(out);
                }
                if (low.size() < high.size()) {
                    low.add(high.pollFirst());
                } else if (low.size() > high.size() + 1) {
                    high.add(low.pollLast());
                }
            }
            if (i >= k - 1) {
                result[i - k + 1] = k % 2 == 1
                        ? numbers[low.last()]
                        : ((long) numbers[low.last()] + numbers[high.first()]) / 2.0;
            }
        }
        return result;
    }
}
