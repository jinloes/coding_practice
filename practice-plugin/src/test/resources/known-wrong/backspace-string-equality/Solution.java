package com.jinloes.practice;

public class Solution {
    public static boolean equalAfterBackspaces(String first, String second) {
        return build(first).equals(build(second));
    }

    private static String build(String text) {
        StringBuilder result = new StringBuilder();
        for (char c : text.toCharArray()) {
            if (c == '#' && result.length() > 0) {
                result.deleteCharAt(result.length() - 1);
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }
}
