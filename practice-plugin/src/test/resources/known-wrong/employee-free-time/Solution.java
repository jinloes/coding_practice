package com.jinloes.practice;
import java.util.*;

public class Solution {
    public static List<int[]> commonFreeTime(List<List<int[]>> schedules) {
        List<int[]> all = new ArrayList<>();
        for (List<int[]> person : schedules) all.addAll(person);
        all.sort((a, b) -> Integer.compare(a[0], b[0]));
        List<int[]> free = new ArrayList<>();
        if (all.isEmpty()) return free;
        int end = all.get(0)[1];
        for (int i = 1; i < all.size(); i++) {
            int[] iv = all.get(i);
            if (iv[0] >= end) {
                free.add(new int[] {end, iv[0]});
                end = iv[1];
            } else {
                end = Math.max(end, iv[1]);
            }
        }
        return free;
    }
}
