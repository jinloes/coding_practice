package com.jinloes.practice;

import java.util.ArrayList;
import java.util.List;

final class Workload {
    static final String UNIT = "call";
    static final int[] SIZES = {2048, 4096, 8192, 16384, 32768};

    private Workload() {}

    static Object prepare(int size) {
        List<List<String>> accounts = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            int group = i / 2;
            accounts.add(List.of("U" + group, "e" + i + "@x", "g" + group + "@x"));
        }
        return accounts;
    }

    @SuppressWarnings("unchecked")
    static void run(Object state) {
        List<List<String>> accounts = (List<List<String>>) state;
        List<List<String>> merged = Solution.mergeAccounts(accounts);
        if (merged.size() != accounts.size() / 2) {
            throw new IllegalStateException("Unexpected merged count");
        }
    }

    static int units(int size) {
        return 1;
    }
}
