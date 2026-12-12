package com.jinloes.practice;

final class Workload {
    static final String UNIT = "string";
    static final int[] SIZES = {4000, 8000, 16000, 32000, 64000};

    private Workload() {
    }

    static Object prepare(int size) {
        int a = size / 2;
        int b = size / 4;
        int c = size - a - b;
        return new int[] {a, b, c};
    }

    static void run(Object state) {
        int[] counts = (int[]) state;
        String result = Solution.buildLongest(counts[0], counts[1], counts[2]);
        if (result.length() != counts[0] + counts[1] + counts[2]) {
            throw new IllegalStateException("Unexpected result length");
        }
    }

    static int units(int size) {
        return 1;
    }
}
