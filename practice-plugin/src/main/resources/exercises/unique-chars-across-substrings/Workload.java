package com.jinloes.practice;

/** Scaling workload for Unique Characters Across Substrings: a cycling A-Z string of the given length. */
final class Workload {
    static final String UNIT = "character";
    static final int[] SIZES = {32768, 65536, 131072, 262144, 524288};

    private Workload() {}

    static Object prepare(int size) {
        StringBuilder text = new StringBuilder(size);
        for (int i = 0; i < size; i++) {
            text.append((char) ('A' + i % 26));
        }
        return text.toString();
    }

    static void run(Object state) {
        String text = (String) state;
        if (Solution.uniqueCharSum(text) < text.length()) {
            throw new IllegalStateException("Every character is unique in its own single-character substring");
        }
    }

    static int units(int size) {
        return 1;
    }
}
