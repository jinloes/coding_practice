package com.jinloes.practice;

final class Workload {
    static final String UNIT = "call";
    static final int[] SIZES = {2048, 4096, 8192, 16384, 32768};

    private Workload() {
    }

    private record State(int size) {
    }

    static Object prepare(int size) {
        return new State(size);
    }

    static void run(Object state) {
        int size = ((State) state).size();
        int distinct = Math.max(1, size / 2);
        Solution stack = new Solution();
        for (int i = 0; i < size; i++) {
            stack.push(i % distinct);
        }
        if (stack.pop() != (size - 1) % distinct) {
            throw new IllegalStateException("unexpected pop");
        }
        for (int i = 1; i < size; i++) {
            stack.pop();
        }
    }

    static int units(int size) {
        return 2 * size;
    }
}
