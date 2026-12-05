package com.jinloes.practice;

public class Solution {
    public static boolean isSubsequence(String needle, String haystack) {
        int matched = 0;
        for (int i = 0; i < haystack.length() && matched < needle.length(); i++) {
            if (haystack.charAt(i) == needle.charAt(matched)) {
                matched++;
            }
        }
        return matched == needle.length();
    }
}
