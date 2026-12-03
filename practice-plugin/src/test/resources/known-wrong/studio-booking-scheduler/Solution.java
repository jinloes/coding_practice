package com.jinloes.practice;

import java.util.Arrays;
import java.util.Comparator;
import java.util.PriorityQueue;

/** Known-wrong candidate: ignores periodic maintenance breaks and always reuses earliest-finishing studio. */
public final class Solution {
    private Solution() {
    }

    public static int[] assignStudios(
            int[][] bookings,
            int resetGap,
            int maintenanceEvery,
            int maintenanceTime) {
        int n = bookings.length;
        int[] result = new int[n];
        if (n == 0) {
            return result;
        }
        int[][] indexed = new int[n][3];
        for (int i = 0; i < n; i++) {
            indexed[i][0] = bookings[i][0];
            indexed[i][1] = bookings[i][1];
            indexed[i][2] = i;
        }
        Arrays.sort(indexed, Comparator.comparingInt(a -> a[0]));
        PriorityQueue<long[]> busy = new PriorityQueue<>(Comparator.comparingLong(a -> a[0]));
        int nextStudioId = 0;
        for (int[] booking : indexed) {
            int studioId;
            if (!busy.isEmpty() && busy.peek()[0] <= booking[0]) {
                studioId = (int) busy.poll()[1];
            } else {
                studioId = nextStudioId++;
            }
            result[booking[2]] = studioId;
            busy.offer(new long[]{(long) booking[1] + resetGap, studioId});
        }
        return result;
    }
}
