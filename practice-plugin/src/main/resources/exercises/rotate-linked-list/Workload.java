package com.jinloes.practice;

final class Workload {
    static final String UNIT = "call";
    static final int[] SIZES = {2000, 4000, 8000, 16000, 32000};

    private Workload() {}

    static Object prepare(int size) {
        Solution.ListNode head = null;
        for (int i = size - 1; i >= 0; i--) {
            Solution.ListNode node = new Solution.ListNode(i);
            node.next = head;
            head = node;
        }
        return new Object[]{head, size / 3 + 1};
    }

    static void run(Object state) {
        Object[] data = (Object[]) state;
        if (Solution.rotateRight((Solution.ListNode) data[0], (Integer) data[1]) == null) {
            throw new IllegalStateException("Expected non-empty result");
        }
    }

    static int units(int size) {
        return 1;
    }
}
