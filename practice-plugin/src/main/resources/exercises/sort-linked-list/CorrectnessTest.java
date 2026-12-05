package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class CorrectnessTest {
    @Test
    void singleNodeIsReturnedUnchanged() {
        Solution.ListNode node = new Solution.ListNode(7);
        assertThat(Solution.sortList(node)).isSameAs(node);
        assertThat(node.next).isNull();
    }

    @Test
    void sortsTwoNodes() {
        assertThat(values(Solution.sortList(build(2, 1)))).containsExactly(1, 2);
        assertThat(values(Solution.sortList(build(1, 2)))).containsExactly(1, 2);
    }

    @Test
    void alreadySortedStaysSorted() {
        assertThat(values(Solution.sortList(build(1, 2, 3, 4, 5)))).containsExactly(1, 2, 3, 4, 5);
    }

    @Test
    void reverseSortedIsSorted() {
        assertThat(values(Solution.sortList(build(5, 4, 3, 2, 1)))).containsExactly(1, 2, 3, 4, 5);
    }

    @Test
    void sortsDuplicates() {
        assertThat(values(Solution.sortList(build(3, 1, 3, 2, 1, 2)))).containsExactly(1, 1, 2, 2, 3, 3);
    }

    @Test
    void allEqualValues() {
        assertThat(values(Solution.sortList(build(4, 4, 4, 4)))).containsExactly(4, 4, 4, 4);
    }

    @Test
    void sortsNegativesAndExtremes() {
        assertThat(values(Solution.sortList(build(0, Integer.MAX_VALUE, -5, Integer.MIN_VALUE, 5))))
                .containsExactly(Integer.MIN_VALUE, -5, 0, 5, Integer.MAX_VALUE);
    }

    @Test
    void sortsOddLengthList() {
        assertThat(values(Solution.sortList(build(9, 8, 7)))).containsExactly(7, 8, 9);
    }

    @Test
    void reusesOriginalNodesWithoutLosingAny() {
        Solution.ListNode head = build(3, 1, 2);
        Map<Solution.ListNode, Boolean> originals = new IdentityHashMap<>();
        for (Solution.ListNode n = head; n != null; n = n.next) {
            originals.put(n, true);
        }
        Solution.ListNode sorted = Solution.sortList(head);
        int count = 0;
        for (Solution.ListNode n = sorted; n != null && count < 10; n = n.next) {
            assertThat(originals).containsKey(n);
            count++;
        }
        assertThat(count).isEqualTo(3);
    }

    @Test
    void equalValuesKeepOriginalOrder() {
        // Equal values are told apart only by node identity.
        Solution.ListNode a = new Solution.ListNode(1);
        Solution.ListNode b = new Solution.ListNode(1);
        Solution.ListNode c = new Solution.ListNode(0);
        a.next = b;
        b.next = c;
        Solution.ListNode result = Solution.sortList(a);
        assertThat(result).isSameAs(c);
        assertThat(result.next).isSameAs(a);
        assertThat(result.next.next).isSameAs(b);
        assertThat(b.next).isNull();
    }

    @Test
    void sortsLongPseudoRandomList() {
        int n = 20_000;
        int[] input = new int[n];
        long seed = 12345;
        for (int i = 0; i < n; i++) {
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            input[i] = (int) (seed % 1000) - 500;
        }
        List<Integer> expected = new ArrayList<>();
        for (int v : input) {
            expected.add(v);
        }
        expected.sort(null);
        assertThat(values(Solution.sortList(build(input)))).isEqualTo(expected);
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
