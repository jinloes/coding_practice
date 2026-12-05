package com.jinloes.practice;

public class Solution {
    private final String[] words;

    public Solution(String[] words) {
        this.words = words.clone();
    }

    public int find(String prefix, String suffix) {
        for (int i = 0; i < words.length; i++) {
            if (words[i].startsWith(prefix) && words[i].endsWith(suffix)) {
                return i;
            }
        }
        return -1;
    }
}
