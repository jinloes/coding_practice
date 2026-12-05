package com.jinloes.practice;

public class Solution {
    public static boolean equalAfterBackspaces(String first, String second) {
        int i = first.length() - 1;
        int j = second.length() - 1;
        while (true) {
            i = nextSurvivor(first, i);
            j = nextSurvivor(second, j);
            if (i < 0 || j < 0) {
                return i < 0 && j < 0;
            }
            if (first.charAt(i) != second.charAt(j)) {
                return false;
            }
            i--;
            j--;
        }
    }

    private static int nextSurvivor(String text, int index) {
        int pending = 0;
        while (index >= 0) {
            if (text.charAt(index) == '#') {
                pending++;
            } else if (pending > 0) {
                pending--;
            } else {
                return index;
            }
            index--;
        }
        return -1;
    }
}
