package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void sortsFourValues() {
        assertThat(values(Solution.sortList(build(4, 2, 1, 3)))).containsExactly(1, 2, 3, 4);
    }

    @Test
    void sortsNegativeAndMixedValues() {
        assertThat(values(Solution.sortList(build(-1, 5, 3, 4, 0)))).containsExactly(-1, 0, 3, 4, 5);
    }

    @Test
    void emptyListStaysNull() {
        assertThat(Solution.sortList(null)).isNull();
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
