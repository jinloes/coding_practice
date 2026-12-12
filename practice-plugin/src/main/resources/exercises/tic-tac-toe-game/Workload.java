package com.jinloes.practice;

final class Workload {
    static final String UNIT = "move";
    static final int[] SIZES = {2000, 4000, 8000, 16000, 32000};

    private Workload() {
    }

    static Object prepare(int size) {
        return size;
    }

    static void run(Object state) {
        int size = (Integer) state;
        Solution game = new Solution(size);
        int sum = 0;
        for (int i = 0; i < size; i++) {
            int player = (i & 1) + 1;
            sum += game.move(i, i, player);
        }
        if (sum != 0) {
            throw new IllegalStateException("Unexpected winner during alternating diagonal moves");
        }
    }

    static int units(int size) {
        return 1;
    }
}
