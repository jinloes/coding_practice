package com.jinloes.practice;

final class Workload {
    static final String UNIT = "call";
    static final int[] SIZES = {8192, 16384, 32768, 65536, 131072};

    private Workload() {}

    static Object prepare(int size) {
        return new String[]{"1".repeat(size), "1"};
    }

    static void run(Object state) {
        String[] pair = (String[]) state;
        String sum = Solution.addBinary(pair[0], pair[1]);
        if (sum.length() != pair[0].length() + 1) {
            throw new IllegalStateException("Unexpected binary sum length");
        }
    }

    static int units(int size) {
        return 1;
    }
}
