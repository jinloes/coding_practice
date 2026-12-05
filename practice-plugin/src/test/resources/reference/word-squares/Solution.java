package com.jinloes.practice;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Solution {
    private Map<String, List<String>> byPrefix;
    private int len;
    private List<List<String>> result;

    public List<List<String>> wordSquares(String[] words) {
        result = new ArrayList<>();
        if (words.length == 0) {
            return result;
        }
        len = words[0].length();
        byPrefix = new HashMap<>();
        for (String word : words) {
            for (int i = 0; i <= len; i++) {
                byPrefix.computeIfAbsent(word.substring(0, i), key -> new ArrayList<>()).add(word);
            }
        }
        search(new ArrayList<>());
        return result;
    }

    private void search(List<String> rows) {
        int depth = rows.size();
        if (depth == len) {
            result.add(new ArrayList<>(rows));
            return;
        }
        StringBuilder prefix = new StringBuilder();
        for (String row : rows) {
            prefix.append(row.charAt(depth));
        }
        for (String candidate : byPrefix.getOrDefault(prefix.toString(), List.of())) {
            rows.add(candidate);
            search(rows);
            rows.remove(rows.size() - 1);
        }
    }
}
