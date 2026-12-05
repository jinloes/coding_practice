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

    // Wrong: ignores wrap-around, so steps >= length leaves the list unrotated.
    public static ListNode rotateRight(ListNode head, int steps) {
        if (head == null || head.next == null) {
            return head;
        }
        int length = 1;
        ListNode tail = head;
        while (tail.next != null) {
            tail = tail.next;
            length++;
        }
        if (steps >= length || steps == 0) {
            return head;
        }
        ListNode newTail = head;
        for (int i = 0; i < length - steps - 1; i++) {
            newTail = newTail.next;
        }
        ListNode newHead = newTail.next;
        newTail.next = null;
        tail.next = head;
        return newHead;
    }
}
