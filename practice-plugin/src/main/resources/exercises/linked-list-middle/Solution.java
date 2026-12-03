package com.jinloes.practice;

public final class Solution {
    private Solution() {
    }

    public static final class ListNode {
        public final int value;
        public ListNode next;

        public ListNode(int value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return "ListNode(" + value + ")";
        }
    }

    public static ListNode middleNode(ListNode head) {
        throw new UnsupportedOperationException("Implement middleNode");
    }
}
