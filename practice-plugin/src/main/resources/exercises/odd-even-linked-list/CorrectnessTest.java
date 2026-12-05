package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CorrectnessTest {
    @Test
    void nullReturnsNull() {
        assertThat(Solution.oddEvenList(null)).isNull();
    }

    @Test
    void singleNodeUnchanged() {
        Solution.ListNode head = build(5);
        assertThat(Solution.oddEvenList(head)).isSameAs(head);
        assertThat(head.next).isNull();
    }

    @Test
    void twoNodesUnchanged() {
        Solution.ListNode head = build(8, 3);
        assertThat(values(Solution.oddEvenList(head))).containsExactly(8, 3);
    }

    @Test
    void threeNodes() {
        assertThat(values(Solution.oddEvenList(build(1, 2, 3)))).containsExactly(1, 3, 2);
    }

    @Test
    void evenLength() {
        assertThat(values(Solution.oddEvenList(build(1, 2, 3, 4, 5, 6)))).containsExactly(1, 3, 5, 2, 4, 6);
    }

    @Test
    void oddLength() {
        assertThat(values(Solution.oddEvenList(build(1, 2, 3, 4, 5)))).containsExactly(1, 3, 5, 2, 4);
    }

    @Test
    void usesPositionsEvenWhenValuesAreUnsorted() {
        assertThat(values(Solution.oddEvenList(build(2, 1, 3, 5, 6, 4, 7)))).containsExactly(2, 3, 6, 7, 1, 5, 4);
    }

    @Test
    void duplicatesAndNegativesKeepRelativeOrder() {
        assertThat(values(Solution.oddEvenList(build(-1, -1, 0, -1, 0)))).containsExactly(-1, 0, 0, -1, -1);
    }

    @Test
    void reusesOriginalNodesAndTerminatesList() {
        Solution.ListNode[] nodes = new Solution.ListNode[6];
        for (int i = 0; i < nodes.length; i++) {
            nodes[i] = new Solution.ListNode(i);
        }
        for (int i = 0; i + 1 < nodes.length; i++) {
            nodes[i].next = nodes[i + 1];
        }
        Solution.ListNode result = Solution.oddEvenList(nodes[0]);
        assertThat(result).isSameAs(nodes[0]);
        assertThat(nodes[0].next).isSameAs(nodes[2]);
        assertThat(nodes[2].next).isSameAs(nodes[4]);
        assertThat(nodes[4].next).isSameAs(nodes[1]);
        assertThat(nodes[1].next).isSameAs(nodes[3]);
        assertThat(nodes[3].next).isSameAs(nodes[5]);
        assertThat(nodes[5].next).isNull();
    }

    @Test
    void handlesLongList() {
        int n = 100_000;
        int[] input = new int[n];
        for (int i = 0; i < n; i++) {
            input[i] = i;
        }
        List<Integer> out = values(Solution.oddEvenList(build(input)));
        assertThat(out).hasSize(n);
        assertThat(out.get(0)).isEqualTo(0);
        assertThat(out.get(1)).isEqualTo(2);
        assertThat(out.get(n / 2 - 1)).isEqualTo(n - 2);
        assertThat(out.get(n / 2)).isEqualTo(1);
        assertThat(out.get(n - 1)).isEqualTo(n - 1);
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
        for (Solution.ListNode n = head; n != null && out.size() < 200_000; n = n.next) {
            out.add(n.value);
        }
        return out;
    }
}
