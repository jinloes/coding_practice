package com.jinloes.practice;

public final class Solution {
    private Solution() {}
    public static String addBinary(String first, String second) {
        return Long.toBinaryString(Long.parseLong(first, 2) + Long.parseLong(second, 2));
    }
}
