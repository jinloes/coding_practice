package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void evenLengthPalindrome() {
        assertThat(Solution.isPalindrome(build(1, 2, 2, 1))).isTrue();
    }

    @Test
    void nonPalindrome() {
        assertThat(Solution.isPalindrome(build(1, 2, 3))).isFalse();
    }

    @Test
    void emptyListIsPalindrome() {
        assertThat(Solution.isPalindrome(null)).isTrue();
    }

    private static Solution.ListNode build(int... values) {
        Solution.ListNode head = null;
        for (int i = values.length - 1; i >= 0; i--) {
            Solution.ListNode node = new Solution.ListNode(values[i]);
            node.next = head;
            head = node;
        }
        return head;
    }
}
