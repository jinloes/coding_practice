package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CorrectnessTest {
    @Test
    void emptyListReturnsNull() {
        assertThat(Solution.middleNode(null)).isNull();
    }

    @Test
    void twoNodeListReturnsSecondNode() {
        Solution.ListNode first = new Solution.ListNode(10);
        Solution.ListNode second = new Solution.ListNode(20);
        first.next = second;
        assertThat(Solution.middleNode(first)).isSameAs(second);
    }
}
