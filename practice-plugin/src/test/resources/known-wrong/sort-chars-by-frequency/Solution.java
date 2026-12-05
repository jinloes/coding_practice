package com.jinloes.practice;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Solution {
    public static String sortByFrequency(String text) {
        Map<Character, Integer> counts = new LinkedHashMap<>();
        for (int i = 0; i < text.length(); i++) {
            counts.merge(text.charAt(i), 1, Integer::sum);
        }
        List<Character> chars = new ArrayList<>(counts.keySet());
        chars.sort((a, b) -> Integer.compare(counts.get(b), counts.get(a)));
        StringBuilder result = new StringBuilder(text.length());
        for (char c : chars) {
            result.append(String.valueOf(c).repeat(counts.get(c)));
        }
        return result.toString();
    }
}
