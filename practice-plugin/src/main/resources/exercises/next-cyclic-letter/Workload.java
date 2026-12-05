package com.jinloes.practice;

/**
 * Scaling workload for Next Cyclic Letter. Input construction happens in prepare,
 * outside the timed region.
 */
final class Workload {
    static final String UNIT = "query";
    static final int[] SIZES = {20_000, 40_000, 80_000, 160_000, 320_000};

    private Workload() {}

    static Object prepare(int size) {
        char[] letters = new char[size];
        for (int i = 0; i < size; i++) {
            letters[i] = (char) ('a' + (int) (i * 25L / size));
        }
        return letters;
    }

    static void run(Object state) {
        char[] letters = (char[]) state;
        for (int i = 0; i < letters.length; i++) {
            char target = (char) ('a' + (i % 26));
            char expected = target >= 'y' ? 'a' : (char) (target + 1);
            char actual = Solution.nextLetter(letters, target);
            if (actual != expected) {
                throw new IllegalStateException("Wrong letter for " + target + ": " + actual);
            }
        }
    }

    static int units(int size) {
        return size;
    }
}
