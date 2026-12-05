package com.jinloes.practice;

final class Workload {
    static final String UNIT = "call";
    static final int[] SIZES = {2000, 4000, 8000, 16000, 32000};

    private Workload() {}

    static Object prepare(int size) {
        Solution.ListNode head = null;
        long seed = 99;
        for (int i = 0; i < size; i++) {
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            Solution.ListNode node = new Solution.ListNode((int) (seed % 100000));
            node.next = head;
            head = node;
        }
        return head;
    }

    static void run(Object state) {
        if (Solution.sortList((Solution.ListNode) state) == null) {
            throw new IllegalStateException("Expected non-empty result");
        }
    }

    static int units(int size) {
        return 1;
    }
}
