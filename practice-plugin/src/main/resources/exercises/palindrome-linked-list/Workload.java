package com.jinloes.practice;

final class Workload {
    static final String UNIT = "call";
    static final int[] SIZES = {5000, 10000, 20000, 40000, 80000};

    private Workload() {}

    static Object prepare(int size) {
        Solution.ListNode head = null;
        for (int i = size - 1; i >= 0; i--) {
            Solution.ListNode node = new Solution.ListNode(Math.min(i, size - 1 - i));
            node.next = head;
            head = node;
        }
        return head;
    }

    static void run(Object state) {
        if (!Solution.isPalindrome((Solution.ListNode) state)) {
            throw new IllegalStateException("Expected palindrome");
        }
    }

    static int units(int size) {
        return 1;
    }
}
