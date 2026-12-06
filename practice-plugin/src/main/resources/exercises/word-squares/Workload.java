package com.jinloes.practice;

import java.util.ArrayList;
import java.util.List;

/**
 * Scaling workload for Word Squares. Backtracking is exponential in word length, so the probe
 * solves a fixed 3-letter binary instance "size" times and keeps every result; time and retained
 * output then grow linearly with size.
 */
final class Workload {
    static final String UNIT = "run";
    static final int[] SIZES = {16, 32, 64, 128, 256};

    private Workload() {
    }

    private record State(String[] words, int repeats, int expected) {
    }

    static Object prepare(int size) {
        int wordLen = 3;
        String[] words = new String[1 << wordLen];
        for (int mask = 0; mask < words.length; mask++) {
            StringBuilder sb = new StringBuilder();
            for (int bit = 0; bit < wordLen; bit++) {
                sb.append((mask >> bit & 1) == 0 ? 'a' : 'b');
            }
            words[mask] = sb.toString();
        }
        return new State(words, size, 1 << (wordLen * (wordLen + 1) / 2));
    }

    static void run(Object state) {
        State s = (State) state;
        List<List<List<String>>> results = new ArrayList<>(s.repeats());
        for (int i = 0; i < s.repeats(); i++) {
            results.add(new Solution().wordSquares(s.words()));
        }
        for (List<List<String>> squares : results) {
            if (squares.size() != s.expected()) {
                throw new IllegalStateException("Wrong result");
            }
        }
    }

    static int units(int size) {
        return 1;
    }
}
