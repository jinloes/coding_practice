package com.jinloes.practice;

final class Workload {
    static final String UNIT = "call";
    static final int[] SIZES = {2048, 4096, 8192, 16384, 32768};

    private static final String[] WORDS = {"ab", "ba", "aab", "abab", "bbb"};

    private Workload() {
    }

    private record State(String text, int expected) {
    }

    static Object prepare(int size) {
        StringBuilder sb = new StringBuilder(size);
        long seed = 12345;
        for (int i = 0; i < size; i++) {
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            sb.append((seed >> 16) % 2 == 0 ? 'a' : 'b');
        }
        String text = sb.toString();
        int expected = 0;
        for (int s = 0; s < size; s++) {
            for (String w : WORDS) {
                if (text.startsWith(w, s)) {
                    expected++;
                }
            }
        }
        return new State(text, expected);
    }

    static void run(Object state) {
        State s = (State) state;
        int[][] pairs = new Solution().indexPairs(s.text(), WORDS);
        if (pairs.length != s.expected()) {
            throw new IllegalStateException("Unexpected pair count");
        }
    }

    static int units(int size) {
        return 1;
    }
}
