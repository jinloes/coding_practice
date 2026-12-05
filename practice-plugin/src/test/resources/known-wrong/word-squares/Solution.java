package com.jinloes.practice;

import java.util.ArrayList;
import java.util.List;

public class Solution {
    public List<List<String>> wordSquares(String[] words) {
        List<List<String>> result = new ArrayList<>();
        if (words.length == 0) {
            return result;
        }
        search(words, words[0].length(), new ArrayList<>(), result);
        return result;
    }

    private void search(String[] words, int len, List<String> rows, List<List<String>> result) {
        int depth = rows.size();
        if (depth == len) {
            result.add(new ArrayList<>(rows));
            return;
        }
        for (String candidate : words) {
            if (rows.contains(candidate)) {
                continue;
            }
            boolean fits = true;
            for (int i = 0; i < depth && fits; i++) {
                fits = rows.get(i).charAt(depth) == candidate.charAt(i);
            }
            if (fits) {
                rows.add(candidate);
                search(words, len, rows, result);
                rows.remove(rows.size() - 1);
            }
        }
    }
}
