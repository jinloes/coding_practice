package com.jinloes.practice;

public class Solution {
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

    // Wrong: drops the unpaired trailing node instead of keeping it in place.
    public static ListNode swapPairs(ListNode head) {
        ListNode dummy = new ListNode(0);
        dummy.next = head;
        ListNode before = dummy;
        while (before.next != null && before.next.next != null) {
            ListNode first = before.next;
            ListNode second = first.next;
            first.next = second.next;
            second.next = first;
            before.next = second;
            before = first;
        }
        if (before.next != null) {
            before.next = null;
        }
        return dummy.next;
    }
}
