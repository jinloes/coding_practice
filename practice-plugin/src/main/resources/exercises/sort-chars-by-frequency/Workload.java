package com.jinloes.practice;

/**
 * Scaling workload for Sort Characters by Frequency. Input construction happens in prepare,
 * outside the timed region.
 */
final class Workload {
    static final String UNIT = "call";
    static final int[] SIZES = {20_000, 40_000, 80_000, 160_000, 320_000};

    private Workload() {}

    static Object prepare(int size) {
        StringBuilder text = new StringBuilder(size);
        long seed = 12345;
        for (int i = 0; i < size; i++) {
            seed = seed * 6364136223846793005L + 1442695040888963407L;
            int bucket = (int) ((seed >>> 33) % 5000);
            text.append((char) (0x100 + bucket));
        }
        return text.toString();
    }

    static void run(Object state) {
        String text = (String) state;
        String result = Solution.sortByFrequency(text);
        if (result.length() != text.length()) {
            throw new IllegalStateException("Result length differs from input length");
        }
    }

    static int units(int size) {
        return 1;
    }
}
