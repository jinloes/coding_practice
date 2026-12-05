package com.jinloes.practice;

import java.util.ArrayList;
import java.util.List;

public class Solution {
    public int[][] indexPairs(String text, String[] words) {
        List<int[]> pairs = new ArrayList<>();
        for (String word : words) {
            int from = 0;
            int at;
            while ((at = text.indexOf(word, from)) >= 0) {
                pairs.add(new int[]{at, at + word.length() - 1});
                from = at + 1;
            }
        }
        return pairs.toArray(new int[0][]);
    }
}
