package com.jinloes.practice;

import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;

public class Solution {
    public List<int[]> smallestPairs(int[] first, int[] second, int k) {
        if (first == null || second == null || k < 0) {
            throw new IllegalArgumentException("invalid arguments");
        }
        List<int[]> result = new ArrayList<>();
        if (k == 0 || first.length == 0 || second.length == 0) {
            return result;
        }
        PriorityQueue<int[]> heap = new PriorityQueue<>(
                (x, y) -> Long.compare((long) first[x[0]] + second[x[1]], (long) first[y[0]] + second[y[1]]));
        for (int i = 0; i < Math.min(first.length, k); i++) {
            heap.add(new int[]{i, 0});
        }
        while (!heap.isEmpty() && result.size() < k) {
            int[] top = heap.poll();
            result.add(new int[]{first[top[0]], second[top[1]]});
            if (top[1] + 1 < second.length) {
                heap.add(new int[]{top[0], top[1] + 1});
            }
        }
        return result;
    }
}
