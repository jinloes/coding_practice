package com.jinloes.practice;

import java.util.Arrays;

public final class Solution {
    private Solution() {
    }

    public static int minDeletions(String s) {
        if (s == null) {
            throw new IllegalArgumentException("Input string must not be null");
        }
        int[] freq = new int[26];
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch < 'a' || ch > 'z') {
                throw new IllegalArgumentException("Invalid character: " + ch);
            }
            freq[ch - 'a']++;
        }
        Arrays.sort(freq);
        int deletions = 0;
        int maxAllowed = Integer.MAX_VALUE;
        for (int i = freq.length - 1; i >= 0 && freq[i] > 0; i--) {
            int count = freq[i];
            if (count > maxAllowed) {
                deletions += count - maxAllowed;
                count = maxAllowed;
            }
            maxAllowed = Math.max(0, count - 1);
        }
        return deletions;
    }
}
