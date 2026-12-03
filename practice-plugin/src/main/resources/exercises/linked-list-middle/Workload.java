package com.jinloes.practice;

final class Workload {
    static final String UNIT = "call";
    static final int[] SIZES = {8192, 16384, 32768, 65536, 131072};

    private Workload() {}

    static Object prepare(int size) {
        Solution.ListNode head = new Solution.ListNode(0);
        Solution.ListNode tail = head;
        for (int i = 1; i < size; i++) {
            tail.next = new Solution.ListNode(i);
            tail = tail.next;
        }
        return new Object[]{head, size / 2};
    }

    static void run(Object state) {
        Object[] pair = (Object[]) state;
        Solution.ListNode mid = Solution.middleNode((Solution.ListNode) pair[0]);
        if (mid == null || mid.value != (Integer) pair[1]) {
            throw new IllegalStateException("Unexpected middle node");
        }
    }

    static int units(int size) {
        return 1;
    }
}
