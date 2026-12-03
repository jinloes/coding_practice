package com.jinloes.practice;

import java.util.Arrays;
import java.util.Comparator;
import java.util.PriorityQueue;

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
        Arrays.sort(indexed, (a, b) -> {
            int cmp = Integer.compare(a[0], b[0]);
            if (cmp != 0) {
                return cmp;
            }
            cmp = Integer.compare(a[1], b[1]);
            if (cmp != 0) {
                return cmp;
            }
            return Integer.compare(a[2], b[2]);
        });

        PriorityQueue<StudioState> busy = new PriorityQueue<>(
                Comparator.comparingLong(StudioState::readyAt)
                        .thenComparingInt(StudioState::studioId));
        PriorityQueue<Integer> available = new PriorityQueue<>();
        int[] usageCounts = new int[n];
        int nextStudioId = 0;

        for (int[] booking : indexed) {
            long start = booking[0];
            long end = booking[1];
            int originalIndex = booking[2];

            while (!busy.isEmpty() && busy.peek().readyAt() <= start) {
                available.offer(busy.poll().studioId());
            }

            int studioId = available.isEmpty() ? nextStudioId++ : available.poll();
            result[originalIndex] = studioId;

            int count = ++usageCounts[studioId];
            long extra = (maintenanceEvery > 0 && count % maintenanceEvery == 0)
                    ? maintenanceTime
                    : 0L;
            long readyAt = end + resetGap + extra;
            busy.offer(new StudioState(readyAt, studioId));
        }
        return result;
    }

    private record StudioState(long readyAt, int studioId) {
    }
}
