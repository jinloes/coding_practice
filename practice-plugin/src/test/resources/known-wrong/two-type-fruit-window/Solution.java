package com.jinloes.practice;

import java.util.HashMap;
import java.util.Map;

public class Solution {
    public static int longestTwoTypes(int[] trees) {
        Map<Integer, Integer> counts = new HashMap<>();
        int left = 0;
        int best = 0;
        for (int right = 0; right < trees.length; right++) {
            counts.merge(trees[right], 1, Integer::sum);
            while (counts.size() > 3) {
                int type = trees[left++];
                if (counts.merge(type, -1, Integer::sum) == 0) {
                    counts.remove(type);
                }
            }
            best = Math.max(best, right - left + 1);
        }
        return best;
    }
}
