package com.jinloes.practice;

public final class Solution {
    private Solution() {
    }

    public static int longestPalindrome(String text) {
        int[] counts = new int[128];
        for (int i = 0; i < text.length(); i++) {
            counts[text.charAt(i)]++;
        }
        int length = 0;
        boolean hasOdd = false;
        for (int count : counts) {
            length += (count / 2) * 2;
            if ((count & 1) == 1) {
                hasOdd = true;
            }
        }
        return hasOdd ? length + 1 : length;
    }
}
