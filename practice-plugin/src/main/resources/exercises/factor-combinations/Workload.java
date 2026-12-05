package com.jinloes.practice;

import java.util.ArrayList;
import java.util.List;

/**
 * Scaling workload for Factor Combinations. One fixed number is factored "size" times and every
 * answer is kept; time and retained output grow linearly with size.
 */
final class Workload {
    static final String UNIT = "run";
    static final int[] SIZES = {16, 32, 64, 128, 256};

    private Workload() {}

    static Object prepare(int size) {
        return size;
    }

    static void run(Object state) {
        int repeats = (Integer) state;
        List<List<List<Integer>>> results = new ArrayList<>(repeats);
        for (int i = 0; i < repeats; i++) {
            results.add(Solution.factorCombinations(5040));
        }
        for (List<List<Integer>> combos : results) {
            if (combos.size() != 391) {
                throw new IllegalStateException("Unexpected combination count");
            }
        }
    }

    static int units(int size) {
        return 1;
    }
}
