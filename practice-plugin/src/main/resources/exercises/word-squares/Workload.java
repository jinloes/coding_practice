package com.jinloes.practice;

final class Workload {
    static final String UNIT = "call";
    static final int[] SIZES = {2, 3, 4, 5};

    private Workload() {
    }

    private record State(String[] words, int expected) {
    }

    static Object prepare(int size) {
        String[] words = new String[1 << size];
        for (int mask = 0; mask < words.length; mask++) {
            StringBuilder sb = new StringBuilder();
            for (int bit = 0; bit < size; bit++) {
                sb.append((mask >> bit & 1) == 0 ? 'a' : 'b');
            }
            words[mask] = sb.toString();
        }
        return new State(words, 1 << (size * (size + 1) / 2));
    }

    static void run(Object state) {
        State s = (State) state;
        if (new Solution().wordSquares(s.words()).size() != s.expected()) {
            throw new IllegalStateException("Wrong result");
        }
    }

    static int units(int size) {
        return size;
    }
}
