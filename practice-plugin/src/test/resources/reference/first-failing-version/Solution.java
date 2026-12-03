package com.jinloes.practice;

import java.util.function.IntPredicate;

public final class Solution {
    private Solution() {
    }

    public static int firstFailing(int totalVersions, IntPredicate isFailing) {
        int low = 1;
        int high = totalVersions;
        int answer = -1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (isFailing.test(mid)) {
                answer = mid;
                high = mid - 1;
            } else {
                low = mid + 1;
            }
        }
        return answer;
    }
}
