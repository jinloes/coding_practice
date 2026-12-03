package com.jinloes.practice;

import java.util.function.IntPredicate;

public final class Solution {
    private Solution() {}
    public static int firstFailing(int totalVersions, IntPredicate isFailing) {
        return isFailing.test(totalVersions) ? totalVersions : -1;
    }
}
