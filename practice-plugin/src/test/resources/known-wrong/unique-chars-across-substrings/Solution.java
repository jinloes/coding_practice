package com.jinloes.practice;

public class Solution {
    /** Bug: counts only substrings that end at or after the character's next equal letter's left side, i.e. ignores the right bound. */
    public static long uniqueCharSum(String text) {
        if (text == null || text.length() > 1_000_000) {
            throw new IllegalArgumentException("text must have at most 1,000,000 characters");
        }
        int n = text.length();
        int[] last = new int[26];
        java.util.Arrays.fill(last, -1);
        long total = 0;
        for (int i = 0; i < n; i++) {
            char c = text.charAt(i);
            if (c < 'A' || c > 'Z') {
                throw new IllegalArgumentException("text must contain only A-Z");
            }
            total += (long) (i - last[c - 'A']) * (n - i);
            last[c - 'A'] = i;
        }
        return total;
    }
}
