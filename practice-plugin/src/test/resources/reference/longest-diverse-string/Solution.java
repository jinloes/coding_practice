package com.jinloes.practice;

public final class Solution {
    private Solution() {
    }

    public static String buildLongest(int a, int b, int c) {
        if (a < 0 || b < 0 || c < 0) {
            throw new IllegalArgumentException("Character counts must be non-negative");
        }
        int[] counts = {a, b, c};
        char[] chars = {'a', 'b', 'c'};
        StringBuilder out = new StringBuilder();
        while (true) {
            int first = -1;
            int second = -1;
            for (int i = 0; i < 3; i++) {
                if (counts[i] == 0) {
                    continue;
                }
                if (first == -1 || counts[i] > counts[first]) {
                    second = first;
                    first = i;
                } else if (second == -1 || counts[i] > counts[second]) {
                    second = i;
                }
            }
            if (first == -1) {
                break;
            }
            int len = out.length();
            int pick = first;
            if (len >= 2 && out.charAt(len - 1) == chars[first] && out.charAt(len - 2) == chars[first]) {
                if (second == -1) {
                    break;
                }
                pick = second;
            }
            out.append(chars[pick]);
            counts[pick]--;
        }
        return out.toString();
    }
}
