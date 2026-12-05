package com.jinloes.practice;

import java.util.HashMap;
import java.util.Map;

public class Solution {
    private final Map<String, Integer> best = new HashMap<>();

    public Solution(String[] words) {
        for (int index = 0; index < words.length; index++) {
            String word = words[index];
            for (int p = 0; p <= word.length(); p++) {
                String prefix = word.substring(0, p);
                for (int s = 0; s <= word.length(); s++) {
                    best.put(prefix + "#" + word.substring(word.length() - s), index);
                }
            }
        }
    }

    public int find(String prefix, String suffix) {
        return best.getOrDefault(prefix + "#" + suffix, -1);
    }
}
