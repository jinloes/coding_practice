package com.jinloes.practice;

import java.util.ArrayList;
import java.util.List;

/**
 * Scaling workload for Letter Case Permutations. One fixed text is expanded "size" times and every
 * result list is kept; time and retained output grow linearly with size.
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
        List<List<String>> results = new ArrayList<>(repeats);
        for (int i = 0; i < repeats; i++) {
            results.add(Solution.casePermutations("a1b2c3d"));
        }
        for (List<String> list : results) {
            if (list.size() != 16) {
                throw new IllegalStateException("Unexpected permutation count");
            }
        }
    }

    static int units(int size) {
        return 1;
    }
}
