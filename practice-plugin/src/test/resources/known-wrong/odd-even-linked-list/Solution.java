package com.jinloes.practice;

import java.util.ArrayList;
import java.util.List;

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

    // Wrong: groups by value parity instead of node position.
    public static ListNode oddEvenList(ListNode head) {
        List<ListNode> odd = new ArrayList<>();
        List<ListNode> even = new ArrayList<>();
        for (ListNode n = head; n != null; n = n.next) {
            if (Math.abs(n.value) % 2 == 1) {
                odd.add(n);
            } else {
                even.add(n);
            }
        }
        odd.addAll(even);
        ListNode dummy = new ListNode(0);
        ListNode tail = dummy;
        for (ListNode n : odd) {
            tail.next = n;
            tail = n;
        }
        tail.next = null;
        return dummy.next;
    }
}
