package com.jinloes.practice;

import java.util.HashSet;
import java.util.Set;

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
        // Known-wrong: only decrements once on collision instead of looping until unique.
        Set<Integer> seen = new HashSet<>();
        int deletions = 0;
        for (int count : freq) {
            if (count == 0) {
                continue;
            }
            if (!seen.add(count)) {
                deletions++;
                if (count - 1 > 0) {
                    seen.add(count - 1);
                }
            }
        }
        return deletions;
    }
}
