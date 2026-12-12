package com.jinloes.practice;

public final class Solution {
    private Solution() {
    }

    public static String buildLongest(int a, int b, int c) {
        if (a < 0 || b < 0 || c < 0) {
            throw new IllegalArgumentException("Character counts must be non-negative");
        }
        // Known-wrong: round-robin appends at most 1 of each letter per round, leaving excess dominant letters unused.
        StringBuilder out = new StringBuilder();
        int ra = a;
        int rb = b;
        int rc = c;
        while (ra > 0 || rb > 0 || rc > 0) {
            boolean progressed = false;
            if (ra > 0 && canAppend(out, 'a')) {
                out.append('a');
                ra--;
                progressed = true;
            }
            if (rb > 0 && canAppend(out, 'b')) {
                out.append('b');
                rb--;
                progressed = true;
            }
            if (rc > 0 && canAppend(out, 'c')) {
                out.append('c');
                rc--;
                progressed = true;
            }
            if (!progressed) {
                break;
            }
        }
        return out.toString();
    }

    private static boolean canAppend(StringBuilder out, char ch) {
        int len = out.length();
        return len < 2 || out.charAt(len - 1) != ch || out.charAt(len - 2) != ch;
    }
}
