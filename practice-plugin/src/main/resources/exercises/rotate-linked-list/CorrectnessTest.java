package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CorrectnessTest {
    @Test
    void returnsNullForNullAnySteps() {
        assertThat(Solution.rotateRight(null, 0)).isNull();
        assertThat(Solution.rotateRight(null, Integer.MAX_VALUE)).isNull();
    }

    @Test
    void zeroStepsReturnsSameHead() {
        Solution.ListNode head = build(1, 2, 3);
        assertThat(Solution.rotateRight(head, 0)).isSameAs(head);
        assertThat(values(head)).containsExactly(1, 2, 3);
    }

    @Test
    void stepsEqualToLengthReturnsSameHead() {
        Solution.ListNode head = build(1, 2, 3);
        assertThat(Solution.rotateRight(head, 3)).isSameAs(head);
        assertThat(values(head)).containsExactly(1, 2, 3);
    }

    @Test
    void singleNodeStaysPut() {
        Solution.ListNode node = new Solution.ListNode(9);
        assertThat(Solution.rotateRight(node, 5)).isSameAs(node);
        assertThat(node.next).isNull();
    }

    @Test
    void rotatesByOneMovesLastToFront() {
        assertThat(values(Solution.rotateRight(build(1, 2, 3, 4), 1))).containsExactly(4, 1, 2, 3);
    }

    @Test
    void rotatesByLengthMinusOne() {
        assertThat(values(Solution.rotateRight(build(1, 2, 3, 4), 3))).containsExactly(2, 3, 4, 1);
    }

    @Test
    void wrapsMultipleTimes() {
        assertThat(values(Solution.rotateRight(build(1, 2, 3, 4, 5), 12))).containsExactly(4, 5, 1, 2, 3);
    }

    @Test
    void handlesHugeStepCount() {
        // 2147483647 % 4 == 3
        assertThat(values(Solution.rotateRight(build(1, 2, 3, 4), Integer.MAX_VALUE)))
                .containsExactly(2, 3, 4, 1);
    }

    @Test
    void rotatesTwoNodes() {
        assertThat(values(Solution.rotateRight(build(1, 2), 1))).containsExactly(2, 1);
        assertThat(values(Solution.rotateRight(build(1, 2), 3))).containsExactly(2, 1);
    }

    @Test
    void reusesNodesAndTerminatesList() {
        Solution.ListNode[] nodes = new Solution.ListNode[4];
        for (int i = 0; i < nodes.length; i++) {
            nodes[i] = new Solution.ListNode(1);
            if (i > 0) {
                nodes[i - 1].next = nodes[i];
            }
        }
        Solution.ListNode result = Solution.rotateRight(nodes[0], 1);
        int[] expectedOrder = {3, 0, 1, 2};
        for (int index : expectedOrder) {
            assertThat(result).isSameAs(nodes[index]);
            result = result.next;
        }
        assertThat(result).isNull();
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
        for (Solution.ListNode n = head; n != null && out.size() < 100_000; n = n.next) {
            out.add(n.value);
        }
        return out;
    }
}
