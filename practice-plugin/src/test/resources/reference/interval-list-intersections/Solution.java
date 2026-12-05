package com.jinloes.practice;

import java.util.ArrayList;
import java.util.List;

public class Solution {
    public static int[][] intersect(int[][] first, int[][] second) {
        List<int[]> out = new ArrayList<>();
        int i = 0;
        int j = 0;
        while (i < first.length && j < second.length) {
            int lo = Math.max(first[i][0], second[j][0]);
            int hi = Math.min(first[i][1], second[j][1]);
            if (lo <= hi) {
                out.add(new int[] {lo, hi});
            }
            if (first[i][1] < second[j][1]) {
                i++;
            } else {
                j++;
            }
        }
        return out.toArray(new int[0][]);
    }
}
