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

    // Wrong: only compares the first and last values.
    public static boolean isPalindrome(ListNode head) {
        List<Integer> values = new ArrayList<>();
        for (ListNode n = head; n != null; n = n.next) {
            values.add(n.value);
        }
        if (values.isEmpty()) {
            return true;
        }
        return values.get(0).equals(values.get(values.size() - 1));
    }
}
