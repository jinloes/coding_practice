package com.jinloes.practice;

public final class Solution {
    private Solution() {
    }

    public static String addBinary(String first, String second) {
        StringBuilder out = new StringBuilder(Math.max(first.length(), second.length()) + 1);
        int i = first.length() - 1;
        int j = second.length() - 1;
        int carry = 0;
        while (i >= 0 || j >= 0 || carry > 0) {
            int sum = carry;
            if (i >= 0) {
                sum += first.charAt(i--) - '0';
            }
            if (j >= 0) {
                sum += second.charAt(j--) - '0';
            }
            out.append((char) ('0' + (sum & 1)));
            carry = sum >>> 1;
        }
        return out.reverse().toString();
    }
}
