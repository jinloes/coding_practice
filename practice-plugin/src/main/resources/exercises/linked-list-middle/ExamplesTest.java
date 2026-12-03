package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void example1() {
        Solution.ListNode head = build(1, 2, 3, 4, 5);
        assertThat(Solution.middleNode(head)).isSameAs(head.next.next);
    }

    @Test
    void example2() {
        Solution.ListNode head = build(1, 2, 3, 4, 5, 6);
        assertThat(Solution.middleNode(head)).isSameAs(head.next.next.next);
    }

    @Test
    void example3() {
        Solution.ListNode head = build(7);
        assertThat(Solution.middleNode(head)).isSameAs(head);
    }

    private static Solution.ListNode build(int... values) {
        Solution.ListNode dummy = new Solution.ListNode(0);
        Solution.ListNode tail = dummy;
        for (int v : values) {
            tail.next = new Solution.ListNode(v);
            tail = tail.next;
        }
        return dummy.next;
    }
}
