package com.jinloes.practice;

public class Solution {
    public static boolean isSubsequence(String needle, String haystack) {
        for (int i = 0; i < needle.length(); i++) {
            if (haystack.indexOf(needle.charAt(i)) < 0) {
                return false;
            }
        }
        return true;
    }
}
