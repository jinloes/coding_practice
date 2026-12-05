package com.jinloes.practice;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Solution {
    public List<String> findConcatenated(String[] words) {
        Set<String> set = new HashSet<>(List.of(words));
        List<String> result = new ArrayList<>();
        for (String word : words) {
            int n = word.length();
            boolean[] dp = new boolean[n + 1];
            dp[0] = true;
            for (int i = 1; i <= n; i++) {
                for (int j = 0; j < i && !dp[i]; j++) {
                    if (dp[j] && !(j == 0 && i == n) && set.contains(word.substring(j, i))) {
                        dp[i] = true;
                    }
                }
            }
            if (dp[n]) {
                result.add(word);
            }
        }
        result.sort(null);
        return result;
    }
}
