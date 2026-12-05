package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CorrectnessTest {
    @Test
    void nullListWithAnyTargetReturnsNull() {
        assertThat(Solution.removeValue(null, 0)).isNull();
    }

    @Test
    void removesLeadingMatches() {
        assertThat(values(Solution.removeValue(build(5, 5, 1, 2), 5))).containsExactly(1, 2);
    }

    @Test
    void removesTrailingMatches() {
        assertThat(values(Solution.removeValue(build(1, 2, 5, 5), 5))).containsExactly(1, 2);
    }

    @Test
    void removesConsecutiveMatchesInMiddle() {
        assertThat(values(Solution.removeValue(build(1, 4, 4, 4, 2), 4))).containsExactly(1, 2);
    }

    @Test
    void noMatchLeavesListUnchanged() {
        Solution.ListNode head = build(1, 2, 3);
        assertThat(Solution.removeValue(head, 9)).isSameAs(head);
        assertThat(values(head)).containsExactly(1, 2, 3);
    }

    @Test
    void singleMatchingNodeReturnsNull() {
        assertThat(Solution.removeValue(build(3), 3)).isNull();
    }

    @Test
    void singleNonMatchingNodeIsKept() {
        assertThat(values(Solution.removeValue(build(3), 4))).containsExactly(3);
    }

    @Test
    void handlesNegativeAndZeroTargets() {
        assertThat(values(Solution.removeValue(build(0, -1, 0, -1, 2), -1))).containsExactly(0, 0, 2);
        assertThat(values(Solution.removeValue(build(0, -1, 0, 2), 0))).containsExactly(-1, 2);
    }

    @Test
    void survivingNodesAreOriginalObjectsInOrder() {
        Solution.ListNode a = new Solution.ListNode(1);
        Solution.ListNode gone = new Solution.ListNode(2);
        Solution.ListNode b = new Solution.ListNode(3);
        a.next = gone;
        gone.next = b;
        Solution.ListNode result = Solution.removeValue(a, 2);
        assertThat(result).isSameAs(a);
        assertThat(result.next).isSameAs(b);
        assertThat(b.next).isNull();
    }

    @Test
    void headChangesWhenFirstNodeRemoved() {
        Solution.ListNode first = new Solution.ListNode(8);
        Solution.ListNode second = new Solution.ListNode(1);
        first.next = second;
        assertThat(Solution.removeValue(first, 8)).isSameAs(second);
    }

    @Test
    void handlesLongListWithoutRecursionLimits() {
        int n = 50_000;
        int[] input = new int[n];
        for (int i = 0; i < n; i++) {
            input[i] = i % 2;
        }
        List<Integer> out = values(Solution.removeValue(build(input), 0));
        assertThat(out).hasSize(n / 2).containsOnly(1);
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
