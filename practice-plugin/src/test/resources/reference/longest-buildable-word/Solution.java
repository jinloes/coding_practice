package com.jinloes.practice;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class Solution {
    public String longestWord(String[] words) {
        String[] sorted = words.clone();
        Arrays.sort(sorted, (x, y) -> x.length() != y.length() ? x.length() - y.length() : x.compareTo(y));
        Set<String> built = new HashSet<>();
        String best = "";
        for (String word : sorted) {
            if (word.isEmpty()) {
                continue;
            }
            if (word.length() == 1 || built.contains(word.substring(0, word.length() - 1))) {
                built.add(word);
                if (word.length() > best.length()) {
                    best = word;
                }
            }
        }
        return best;
    }
}
