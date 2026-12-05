package com.jinloes.practice;

public class Solution {
    public static int longestTwoTypes(int[] trees) {
        int typeA = -1;
        int typeB = -1;
        int lastType = -1;
        int lastRun = 0;
        int current = 0;
        int best = 0;
        for (int tree : trees) {
            if (tree == typeA || tree == typeB) {
                current++;
            } else {
                current = lastRun + 1;
                typeA = lastType;
                typeB = tree;
            }
            if (tree == lastType) {
                lastRun++;
            } else {
                lastType = tree;
                lastRun = 1;
            }
            if (current > best) {
                best = current;
            }
        }
        return best;
    }
}
