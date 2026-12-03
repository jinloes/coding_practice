package com.jinloes.practice;

final class Workload {
    static final String UNIT = "call";
    static final int[] SIZES = {8192, 16384, 32768, 65536, 131072};

    private Workload() {}

    static Object prepare(int size) {
        StringBuilder sb = new StringBuilder(size);
        for (int i = 0; i < size; i++) {
            sb.append((char) ('a' + (i % 26)));
        }
        return sb.toString();
    }

    static void run(Object state) {
        String text = (String) state;
        if (Solution.longestPalindrome(text) <= 0) {
            throw new IllegalStateException("Unexpected palindrome length");
        }
    }

    static int units(int size) {
        return 1;
    }
}
