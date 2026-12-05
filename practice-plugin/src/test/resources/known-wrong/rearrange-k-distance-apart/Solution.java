package com.jinloes.practice;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.PriorityQueue;

public class Solution {
    public String rearrange(String text, int k) {
        if (text == null || k < 0) {
            throw new IllegalArgumentException("text must be non-null and k non-negative");
        }
        k = Math.min(k, 2);
        if (k <= 1 || text.isEmpty()) {
            return text;
        }
        int[] counts = new int[26];
        for (int i = 0; i < text.length(); i++) {
            counts[text.charAt(i) - 'a']++;
        }
        PriorityQueue<int[]> heap = new PriorityQueue<>((a, b) -> b[1] - a[1]);
        for (int c = 0; c < 26; c++) {
            if (counts[c] > 0) {
                heap.add(new int[] {c, counts[c]});
            }
        }
        Deque<int[]> cooling = new ArrayDeque<>();
        StringBuilder out = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            if (!cooling.isEmpty() && cooling.peekFirst()[2] <= i) {
                int[] back = cooling.pollFirst();
                heap.add(new int[] {back[0], back[1]});
            }
            if (heap.isEmpty()) {
                return "";
            }
            int[] top = heap.poll();
            out.append((char) ('a' + top[0]));
            if (top[1] > 1) {
                cooling.addLast(new int[] {top[0], top[1] - 1, i + k});
            }
        }
        return out.toString();
    }
}
