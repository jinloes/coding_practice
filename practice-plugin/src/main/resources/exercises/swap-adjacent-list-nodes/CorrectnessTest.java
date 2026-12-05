package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CorrectnessTest {
    @Test
    void returnsNullForNull() {
        assertThat(Solution.swapPairs(null)).isNull();
    }

    @Test
    void returnsSameNodeForSingleNode() {
        Solution.ListNode node = new Solution.ListNode(5);
        assertThat(Solution.swapPairs(node)).isSameAs(node);
        assertThat(node.next).isNull();
    }

    @Test
    void swapsTwoNodes() {
        assertThat(values(Solution.swapPairs(build(1, 2)))).containsExactly(2, 1);
    }

    @Test
    void keepsLastOfFiveNodes() {
        assertThat(values(Solution.swapPairs(build(1, 2, 3, 4, 5)))).containsExactly(2, 1, 4, 3, 5);
    }

    @Test
    void swapsSixNodesAndTerminatesList() {
        assertThat(values(Solution.swapPairs(build(1, 2, 3, 4, 5, 6)))).containsExactly(2, 1, 4, 3, 6, 5);
    }

    @Test
    void reusesNodesInsteadOfSwappingValues() {
        Solution.ListNode[] nodes = new Solution.ListNode[5];
        for (int i = 0; i < nodes.length; i++) {
            nodes[i] = new Solution.ListNode(7);
            if (i > 0) {
                nodes[i - 1].next = nodes[i];
            }
        }
        Solution.ListNode result = Solution.swapPairs(nodes[0]);
        int[] expectedOrder = {1, 0, 3, 2, 4};
        for (int index : expectedOrder) {
            assertThat(result).as("node order for index " + index).isSameAs(nodes[index]);
            result = result.next;
        }
        assertThat(result).isNull();
    }

    @Test
    void preservesDuplicateAndNegativeValues() {
        assertThat(values(Solution.swapPairs(build(-1, -1, 0, 0, 9)))).containsExactly(-1, -1, 0, 0, 9);
        assertThat(values(Solution.swapPairs(build(-3, 8, 8, -3)))).containsExactly(8, -3, -3, 8);
    }

    @Test
    void handlesLongList() {
        int[] input = new int[5001];
        List<Integer> expected = new ArrayList<>();
        for (int i = 0; i < input.length; i++) {
            input[i] = i;
        }
        for (int i = 0; i + 1 < input.length; i += 2) {
            expected.add(i + 1);
            expected.add(i);
        }
        expected.add(5000);
        assertThat(values(Solution.swapPairs(build(input)))).isEqualTo(expected);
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
