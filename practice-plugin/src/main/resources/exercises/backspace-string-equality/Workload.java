package com.jinloes.practice;

/**
 * Scaling workload for Backspace String Equality. Input construction happens in prepare,
 * outside the timed region.
 */
final class Workload {
    static final String UNIT = "call";
    static final int[] SIZES = {100_000, 200_000, 400_000, 800_000, 1_600_000};

    private Workload() {}

    static Object prepare(int size) {
        StringBuilder first = new StringBuilder(size);
        for (int i = 0; i < size; i++) {
            first.append((char) ('a' + i % 26));
        }
        String firstText = first.toString();
        String secondText = "x#".repeat(size / 4) + firstText;
        return new String[] {firstText, secondText};
    }

    static void run(Object state) {
        String[] strings = (String[]) state;
        if (!Solution.equalAfterBackspaces(strings[0], strings[1])) {
            throw new IllegalStateException("Expected equal results");
        }
    }

    static int units(int size) {
        return 1;
    }
}
