package com.jinloes.practice;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Solution {
    /** Bug: writes each abbreviated letter as its own 1, so adjacent numbers appear. */
    public static List<String> abbreviations(String word) {
        if (word == null || word.length() > 12 || !word.matches("[a-z]*")) {
            throw new IllegalArgumentException("word must be up to 12 lowercase letters");
        }
        int length = word.length();
        List<String> result = new ArrayList<>(1 << length);
        for (int mask = 0; mask < (1 << length); mask++) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < length; i++) {
                sb.append((mask >> i & 1) == 1 ? "1" : String.valueOf(word.charAt(i)));
            }
            result.add(sb.toString());
        }
        Collections.sort(result);
        return result;
    }
}
