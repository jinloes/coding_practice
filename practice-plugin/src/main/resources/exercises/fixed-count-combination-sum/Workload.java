package com.jinloes.practice;

import java.util.ArrayList;
import java.util.List;

/**
 * Scaling workload for Fixed-Count Digit Combination Sum. The digit range is fixed, so the probe
 * answers one fixed query "size" times and keeps every result; time and retained output grow
 * linearly with size.
 */
final class Workload {
    static final String UNIT = "query";
    static final int[] SIZES = {16, 32, 64, 128, 256};

    private Workload() {}

    static Object prepare(int size) {
        return size;
    }

    static void run(Object state) {
        int repeats = (Integer) state;
        List<List<List<Integer>>> results = new ArrayList<>(repeats);
        for (int i = 0; i < repeats; i++) {
            results.add(Solution.digitCombinations(3, 15));
        }
        for (List<List<Integer>> combos : results) {
            if (combos.size() != 8) {
                throw new IllegalStateException("Unexpected combination count");
            }
        }
    }

    static int units(int size) {
        return 1;
    }
}
