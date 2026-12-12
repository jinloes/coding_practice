package com.jinloes.practice;

final class Workload {
    static final String UNIT = "string";
    static final int[] SIZES = {8000, 16000, 32000, 64000, 128000};

    private Workload() {
    }

    static Object prepare(int size) {
        StringBuilder sb = new StringBuilder(size);
        for (int i = 0; i < size; i++) {
            sb.append((char) ('a' + (i % 26)));
        }
        return sb.toString();
    }

    static void run(Object state) {
        int deletions = Solution.minDeletions((String) state);
        if (deletions < 0) {
            throw new IllegalStateException("Expected non-negative deletions");
        }
    }

    static int units(int size) {
        return 1;
    }
}
