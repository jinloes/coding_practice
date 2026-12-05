package com.jinloes.practice;

public class Solution {
    public static long uniqueCharSum(String text) {
        if (text == null || text.length() > 1_000_000) {
            throw new IllegalArgumentException("text must have at most 1,000,000 characters");
        }
        int n = text.length();
        int[] last = new int[26];
        int[] prev = new int[26];
        java.util.Arrays.fill(last, -1);
        java.util.Arrays.fill(prev, -1);
        long total = 0;
        for (int i = 0; i < n; i++) {
            char c = text.charAt(i);
            if (c < 'A' || c > 'Z') {
                throw new IllegalArgumentException("text must contain only A-Z");
            }
            int k = c - 'A';
            total += (long) (last[k] - prev[k]) * (i - last[k]) * (last[k] < 0 ? 0 : 1);
            prev[k] = last[k];
            last[k] = i;
        }
        for (int k = 0; k < 26; k++) {
            if (last[k] >= 0) {
                total += (long) (last[k] - prev[k]) * (n - last[k]);
            }
        }
        return total;
    }
}
