package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CorrectnessTest {
    @Test
    void nullIsPalindrome() {
        assertThat(Solution.isPalindrome(null)).isTrue();
    }

    @Test
    void singleNodeIsPalindrome() {
        assertThat(Solution.isPalindrome(build(9))).isTrue();
    }

    @Test
    void oddLengthPalindrome() {
        assertThat(Solution.isPalindrome(build(1, 2, 3, 2, 1))).isTrue();
    }

    @Test
    void evenLengthPalindrome() {
        assertThat(Solution.isPalindrome(build(4, 5, 5, 4))).isTrue();
    }

    @Test
    void twoEqualNodes() {
        assertThat(Solution.isPalindrome(build(3, 3))).isTrue();
    }

    @Test
    void twoDifferentNodes() {
        assertThat(Solution.isPalindrome(build(3, 4))).isFalse();
    }

    @Test
    void endsMatchButMiddleDiffers() {
        assertThat(Solution.isPalindrome(build(1, 2, 3, 4, 1))).isFalse();
        assertThat(Solution.isPalindrome(build(1, 2, 3, 1))).isFalse();
    }

    @Test
    void differenceOnlyAtInnerPair() {
        assertThat(Solution.isPalindrome(build(7, 1, 2, 2, 3, 7))).isFalse();
    }

    @Test
    void handlesNegativeValuesAndZeros() {
        assertThat(Solution.isPalindrome(build(-1, 0, -1))).isTrue();
        assertThat(Solution.isPalindrome(build(-1, 0, 1))).isFalse();
    }

    @Test
    void sameValuesRegardlessOfOrderAreNotEnough() {
        assertThat(Solution.isPalindrome(build(1, 1, 2, 2))).isFalse();
    }

    @Test
    void listValuesRemainInOriginalOrderAfterCall() {
        Solution.ListNode head = build(1, 2, 3, 2, 1);
        Solution.isPalindrome(head);
        assertThat(values(head)).containsExactly(1, 2, 3, 2, 1);
        Solution.ListNode other = build(1, 2, 3, 4);
        Solution.isPalindrome(other);
        assertThat(values(other)).containsExactly(1, 2, 3, 4);
    }

    @Test
    void handlesLongListWithoutRecursionLimits() {
        int n = 100_001;
        int[] input = new int[n];
        for (int i = 0; i < n; i++) {
            input[i] = Math.min(i, n - 1 - i);
        }
        assertThat(Solution.isPalindrome(build(input))).isTrue();
        input[n / 2 - 1] = -5;
        assertThat(Solution.isPalindrome(build(input))).isFalse();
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

    private static List<Integer> values(Solution.ListNode head) {
        List<Integer> out = new ArrayList<>();
        for (Solution.ListNode n = head; n != null && out.size() < 10_000; n = n.next) {
            out.add(n.value);
        }
        return out;
    }
}
