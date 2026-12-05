package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void removesMatchesInMiddleAndEnd() {
        assertThat(values(Solution.removeValue(build(1, 2, 6, 3, 6), 6))).containsExactly(1, 2, 3);
    }

    @Test
    void removingEveryNodeReturnsNull() {
        assertThat(Solution.removeValue(build(7, 7, 7), 7)).isNull();
    }

    @Test
    void emptyListReturnsNull() {
        assertThat(Solution.removeValue(null, 1)).isNull();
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
