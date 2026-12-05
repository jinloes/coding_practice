package com.jinloes.practice;

/**
 * Scaling workload for Is Subsequence. Input construction happens in prepare,
 * outside the timed region.
 */
final class Workload {
    static final String UNIT = "call";
    static final int[] SIZES = {100_000, 200_000, 400_000, 800_000, 1_600_000};

    private Workload() {}

    static Object prepare(int size) {
        StringBuilder haystack = new StringBuilder(size);
        StringBuilder needle = new StringBuilder(size / 2 + 1);
        for (int i = 0; i < size; i++) {
            char c = (char) ('a' + i % 26);
            haystack.append(c);
            if (i % 2 == 0) {
                needle.append(c);
            }
        }
        return new String[] {needle.toString(), haystack.toString()};
    }

    static void run(Object state) {
        String[] strings = (String[]) state;
        if (!Solution.isSubsequence(strings[0], strings[1])) {
            throw new IllegalStateException("Expected a subsequence");
        }
    }

    static int units(int size) {
        return 1;
    }
}
